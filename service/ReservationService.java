package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.enums.ReservationStatus;
import com.kannan.project.DeskHub.dto.ReservationDto;
import com.kannan.project.DeskHub.dto.ReservationRequest;
import com.kannan.project.DeskHub.dto.SpaceReportDto;
import com.stripe.model.Event;
import java.time.LocalDate;
import java.util.List;

public interface ReservationService {
    ReservationDto initialiseReservation(ReservationRequest request);
    ReservationDto addMembers(Long reservationId, List<Long> memberIdList);
    String initiatePayment(Long reservationId);
    void capturePayment(Event event);
    void cancelReservation(Long reservationId);
    ReservationStatus getReservationStatus(Long reservationId);
    List<ReservationDto> getAllReservationsBySpaceId(Long spaceId);
    SpaceReportDto getSpaceReport(Long spaceId, LocalDate startDate, LocalDate endDate);
    List<ReservationDto> getMyReservations();
}
