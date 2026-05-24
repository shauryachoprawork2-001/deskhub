package com.kannan.project.DeskHub.dto;

import com.kannan.project.DeskHub.Entity.DeskType;
import lombok.Data;

import java.math.BigDecimal;

// Was RoomPriceDto — JPQL projection
// Note: JPQL AVG() and CASE/WHEN with AVG return Double, so we accept Double and convert
@Data
public class DeskTypePriceDto {
    private DeskType deskType;
    private BigDecimal price;

    public DeskTypePriceDto(DeskType deskType, Double price) {
        this.deskType = deskType;
        this.price = price != null ? BigDecimal.valueOf(price) : null;
    }
}
