package com.kannan.project.DeskHub.strategy;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;

@RequiredArgsConstructor
public class SurgePricingStrategy implements PricingStrategy {

    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(DeskInventory inventory) {
        // Multiplies by operator-set surge factor (e.g. 1.5 for a busy conference day)
        return wrapped.calculatePrice(inventory).multiply(inventory.getSurgeFactor());
    }
}
