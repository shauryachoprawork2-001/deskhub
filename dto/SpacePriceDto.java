package com.kannan.project.DeskHub.dto;

import com.kannan.project.DeskHub.Entity.Space;
import lombok.Data;

import java.math.BigDecimal;

// Was HotelPriceDto — used internally in JPQL projections
// Note: JPQL AVG() returns Double, so we accept Double and convert to BigDecimal
@Data
public class SpacePriceDto {
    private Space space;
    private BigDecimal price;

    public SpacePriceDto(Space space, Double price) {
        this.space = space;
        this.price = price != null ? BigDecimal.valueOf(price) : BigDecimal.ZERO;
    }
}
