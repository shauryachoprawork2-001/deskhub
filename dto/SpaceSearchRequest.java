package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.time.LocalDate;

// Was HotelSearchRequest
@Data
public class SpaceSearchRequest {
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer desksCount;
    private Integer page = 0;
    private Integer size = 10;
}
