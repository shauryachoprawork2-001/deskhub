package com.kannan.project.DeskHub.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// Was InventoryDto
@Data
public class DeskInventoryDto {
    private Long id;
    private LocalDate date;
    private Integer totalCount;
    private Integer bookedCount;
    private Integer reservedCount;
    private BigDecimal surgeFactor;
    private BigDecimal price;
    private Boolean closed;
}
