package com.kannan.project.DeskHub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

// Was HotelInfoDto
@Data
@AllArgsConstructor
public class SpaceInfoDto {
    private SpaceDto space;
    private List<DeskTypePriceResponseDto> deskTypes;
}
