package com.kannan.project.DeskHub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

// Was HotelReportDto
@Data
@AllArgsConstructor
public class SpaceReportDto {
    private Long totalConfirmedReservations;
    private BigDecimal totalRevenue;
    private BigDecimal avgRevenuePerReservation;
}
