package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.time.LocalDate;

// Was BookingRequest
@Data
public class ReservationRequest {
    private Long spaceId;
    private Long deskTypeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer desksCount;
}
