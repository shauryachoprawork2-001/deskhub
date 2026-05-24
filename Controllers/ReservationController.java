package com.kannan.project.DeskHub.Controllers;

import com.kannan.project.DeskHub.dto.ReservationDto;
import com.kannan.project.DeskHub.dto.ReservationPaymentInitResponseDto;
import com.kannan.project.DeskHub.dto.ReservationRequest;
import com.kannan.project.DeskHub.dto.ReservationStatusResponseDto;
import com.kannan.project.DeskHub.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// Was HotelBookingController
@RestController
@RequiredArgsConstructor
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/init")
    @Operation(summary = "Initialise a desk reservation", tags = {"Reservation Flow"})
    public ResponseEntity<ReservationDto> initialiseReservation(@RequestBody ReservationRequest request) {
        return ResponseEntity.ok(reservationService.initialiseReservation(request));
    }

    @PostMapping("/{reservationId}/addMembers")
    @Operation(summary = "Add team member IDs to the reservation", tags = {"Reservation Flow"})
    public ResponseEntity<ReservationDto> addMembers(@PathVariable Long reservationId,
                                                     @RequestBody List<Long> memberIdList) {
        return ResponseEntity.ok(reservationService.addMembers(reservationId, memberIdList));
    }

    @PostMapping("/{reservationId}/payments")
    @Operation(summary = "Initiate Stripe payment for the reservation", tags = {"Reservation Flow"})
    public ResponseEntity<ReservationPaymentInitResponseDto> initiatePayment(@PathVariable Long reservationId) {
        String sessionUrl = reservationService.initiatePayment(reservationId);
        return ResponseEntity.ok(new ReservationPaymentInitResponseDto(sessionUrl));
    }

    @PostMapping("/{reservationId}/cancel")
    @Operation(summary = "Cancel a confirmed reservation", tags = {"Reservation Flow"})
    public ResponseEntity<Void> cancelReservation(@PathVariable Long reservationId) {
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{reservationId}/status")
    @Operation(summary = "Get reservation status", tags = {"Reservation Flow"})
    public ResponseEntity<ReservationStatusResponseDto> getReservationStatus(@PathVariable Long reservationId) {
        return ResponseEntity.ok(new ReservationStatusResponseDto(reservationService.getReservationStatus(reservationId)));
    }
}
