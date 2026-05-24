package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.math.BigDecimal;

// Was RoomPriceResponseDto
@Data
public class DeskTypePriceResponseDto {
    private Long id;
    private String type;
    private BigDecimal basePrice;
    private String[] amenities;
    private Integer totalCount;
    private Integer capacity;
    private BigDecimal price; // average price across the search date range
}
