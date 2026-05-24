package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.*;
import com.kannan.project.DeskHub.Entity.enums.ReservationStatus;
import com.kannan.project.DeskHub.dto.ReservationDto;
import com.kannan.project.DeskHub.dto.ReservationRequest;
import com.kannan.project.DeskHub.dto.SpaceReportDto;
import com.kannan.project.DeskHub.exception.ResourceNotFoundException;
import com.kannan.project.DeskHub.exception.UnAuthorisedException;
import com.kannan.project.DeskHub.repository.*;
import com.kannan.project.DeskHub.strategy.PricingService;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static com.kannan.project.DeskHub.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final TeamMemberRepository teamMemberRepository;
    private final ModelMapper modelMapper;
    private final ReservationRepository reservationRepository;
    private final SpaceRepository spaceRepository;
    private final DeskTypeRepository deskTypeRepository;
    private final DeskInventoryRepository deskInventoryRepository;
    private final CheckoutService checkoutService;
    private final PricingService pricingService;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    @Transactional
    public ReservationDto initialiseReservation(ReservationRequest request) {
        log.info("Initialising reservation for space: {}, deskType: {}, dates {}-{}",
                request.getSpaceId(), request.getDeskTypeId(), request.getStartDate(), request.getEndDate());

        Space space = spaceRepository.findById(request.getSpaceId())
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with id: " + request.getSpaceId()));

        DeskType deskType = deskTypeRepository.findById(request.getDeskTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("DeskType not found with id: " + request.getDeskTypeId()));

        List<DeskInventory> inventoryList = deskInventoryRepository.findAndLockAvailableInventory(
                deskType.getId(), request.getStartDate(), request.getEndDate(), request.getDesksCount());

        long daysCount = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;

        if (inventoryList.size() != daysCount) {
            throw new IllegalStateException("Desks are not available for the selected dates");
        }

        deskInventoryRepository.initReservation(deskType.getId(), request.getStartDate(),
                request.getEndDate(), request.getDesksCount());

        BigDecimal priceForOneDesk = pricingService.calculateTotalPrice(inventoryList);
        BigDecimal totalPrice = priceForOneDesk.multiply(BigDecimal.valueOf(request.getDesksCount()));

        Reservation reservation = Reservation.builder()
                .reservationStatus(ReservationStatus.RESERVED)
                .space(space)
                .deskType(deskType)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .user(getCurrentUser())
                .desksCount(request.getDesksCount())
                .amount(totalPrice)
                .build();

        reservation = reservationRepository.save(reservation);
        return modelMapper.map(reservation, ReservationDto.class);
    }

    @Override
    @Transactional
    public ReservationDto addMembers(Long reservationId, List<Long> memberIdList) {
        log.info("Adding members to reservation with id: {}", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        User user = getCurrentUser();
        if (!user.equals(reservation.getUser())) {
            throw new UnAuthorisedException("Reservation does not belong to this user with id: " + user.getId());
        }

        if (hasReservationExpired(reservation)) {
            throw new IllegalStateException("Reservation has already expired");
        }

        if (reservation.getReservationStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException("Reservation is not in RESERVED state; cannot add members");
        }

        for (Long memberId : memberIdList) {
            TeamMember member = teamMemberRepository.findById(memberId)
                    .orElseThrow(() -> new ResourceNotFoundException("Team member not found with id: " + memberId));
            reservation.getMembers().add(member);
        }

        reservation.setReservationStatus(ReservationStatus.MEMBERS_ADDED);
        reservation = reservationRepository.save(reservation);
        return modelMapper.map(reservation, ReservationDto.class);
    }

    @Override
    @Transactional
    public String initiatePayment(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        User user = getCurrentUser();
        if (!user.equals(reservation.getUser())) {
            throw new UnAuthorisedException("Reservation does not belong to this user with id: " + user.getId());
        }

        if (hasReservationExpired(reservation)) {
            throw new IllegalStateException("Reservation has already expired");
        }

        String sessionUrl = checkoutService.getCheckoutSession(reservation,
                frontendUrl + "/payments/" + reservationId + "/status",
                frontendUrl + "/payments/" + reservationId + "/status");

        reservation.setReservationStatus(ReservationStatus.PAYMENT_PENDING);
        reservationRepository.save(reservation);

        return sessionUrl;
    }

    @Override
    @Transactional
    public void capturePayment(Event event) {
        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
            if (session == null) return;

            String sessionId = session.getId();
            Reservation reservation = reservationRepository.findByPaymentSessionId(sessionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation not found for session ID: " + sessionId));

            reservation.setReservationStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(reservation);

            deskInventoryRepository.findAndLockReservedInventory(
                    reservation.getDeskType().getId(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    reservation.getDesksCount());

            deskInventoryRepository.confirmReservation(
                    reservation.getDeskType().getId(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    reservation.getDesksCount());

            log.info("Successfully confirmed reservation with ID: {}", reservation.getId());
        } else {
            log.warn("Unhandled Stripe event type: {}", event.getType());
        }
    }

    @Override
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        User user = getCurrentUser();
        if (!user.equals(reservation.getUser())) {
            throw new UnAuthorisedException("Reservation does not belong to this user with id: " + user.getId());
        }

        if (reservation.getReservationStatus() != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed reservations can be cancelled");
        }

        reservation.setReservationStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        deskInventoryRepository.findAndLockReservedInventory(
                reservation.getDeskType().getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getDesksCount());

        deskInventoryRepository.cancelReservation(
                reservation.getDeskType().getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getDesksCount());

        try {
            Session session = Session.retrieve(reservation.getPaymentSessionId());
            RefundCreateParams refundParams = RefundCreateParams.builder()
                    .setPaymentIntent(session.getPaymentIntent())
                    .build();
            Refund.create(refundParams);
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ReservationStatus getReservationStatus(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        User user = getCurrentUser();
        if (!user.equals(reservation.getUser())) {
            throw new UnAuthorisedException("Reservation does not belong to this user with id: " + user.getId());
        }

        return reservation.getReservationStatus();
    }

    @Override
    public List<ReservationDto> getAllReservationsBySpaceId(Long spaceId) {
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with id: " + spaceId));

        User user = getCurrentUser();
        if (!user.equals(space.getOwner())) {
            throw new AccessDeniedException("You are not the owner of space with id: " + spaceId);
        }

        return reservationRepository.findBySpace(space).stream()
                .map(r -> modelMapper.map(r, ReservationDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public SpaceReportDto getSpaceReport(Long spaceId, LocalDate startDate, LocalDate endDate) {
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with id: " + spaceId));

        User user = getCurrentUser();
        if (!user.equals(space.getOwner())) {
            throw new AccessDeniedException("You are not the owner of space with id: " + spaceId);
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Reservation> reservations = reservationRepository.findBySpaceAndCreatedAtBetween(
                space, startDateTime, endDateTime);

        long totalConfirmed = reservations.stream()
                .filter(r -> r.getReservationStatus() == ReservationStatus.CONFIRMED)
                .count();

        BigDecimal totalRevenue = reservations.stream()
                .filter(r -> r.getReservationStatus() == ReservationStatus.CONFIRMED)
                .map(Reservation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgRevenue = totalConfirmed == 0 ? BigDecimal.ZERO :
                totalRevenue.divide(BigDecimal.valueOf(totalConfirmed), RoundingMode.HALF_UP);

        return new SpaceReportDto(totalConfirmed, totalRevenue, avgRevenue);
    }

    @Override
    public List<ReservationDto> getMyReservations() {
        User user = getCurrentUser();
        return reservationRepository.findByUser(user).stream()
                .map(r -> modelMapper.map(r, ReservationDto.class))
                .collect(Collectors.toList());
    }

    public boolean hasReservationExpired(Reservation reservation) {
        return reservation.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }
}
