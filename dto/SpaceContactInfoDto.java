package com.kannan.project.DeskHub.dto;

import lombok.Data;

// Was embedded in HotelDto
@Data
public class SpaceContactInfoDto {
    private String address;
    private String phoneNumber;
    private String email;
    private String location;
}
