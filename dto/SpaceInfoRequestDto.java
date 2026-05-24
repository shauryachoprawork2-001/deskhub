package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.time.LocalDate;

// Was HotelInfoRequestDto
@Data
public class SpaceInfoRequestDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private Long desksCount;
}
