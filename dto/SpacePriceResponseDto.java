package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.math.BigDecimal;

// Was HotelPriceResponseDto — what the search API returns to the client
@Data
public class SpacePriceResponseDto {
    private Long id;
    private String name;
    private String city;
    private String[] photos;
    private String[] amenities;
    private BigDecimal price; // cheapest desk price across the date range
}
