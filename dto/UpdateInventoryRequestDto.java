package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// Name unchanged — operator updates surge factor and closed flag for a date range
@Data
public class UpdateInventoryRequestDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean closed;
    private BigDecimal surgeFactor;
}
