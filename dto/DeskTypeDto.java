package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.math.BigDecimal;

// Was RoomDto
@Data
public class DeskTypeDto {
    private Long id;
    private String type;
    private BigDecimal basePrice;
    private String[] photos;
    private String[] amenities;
    private Integer totalCount;
    private Integer capacity;
    private boolean active;
}
