package com.kannan.project.DeskHub.dto;

import com.kannan.project.DeskHub.Entity.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

// Was BookingStatusResponseDto
@Data
@AllArgsConstructor
public class ReservationStatusResponseDto {
    private ReservationStatus reservationStatus;
}
