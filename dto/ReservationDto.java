package com.kannan.project.DeskHub.dto;

import com.kannan.project.DeskHub.Entity.enums.ReservationStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

// Was BookingDto
@Data
public class ReservationDto {
    private Long id;
    private SpaceDto space;
    private DeskTypeDto deskType;
    private Integer desksCount;
    private LocalDate startDate;
    private LocalDate endDate;
    private ReservationStatus reservationStatus;
    private Set<TeamMemberDto> members;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}
