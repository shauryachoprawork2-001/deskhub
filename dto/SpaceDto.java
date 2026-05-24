package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.time.LocalDateTime;

// Was HotelDto
@Data
public class SpaceDto {
    private Long id;
    private String name;
    private String city;
    private String[] photos;
    private String[] amenities;
    private SpaceContactInfoDto contactInfo;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
