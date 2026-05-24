package com.kannan.project.DeskHub.strategy;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@RequiredArgsConstructor
public class UrgencyPricingStrategy implements PricingStrategy {

    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(DeskInventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        // Add 15% for last-minute bookings within 7 days
        LocalDate today = LocalDate.now();
        if (!inventory.getDate().isBefore(today) && inventory.getDate().isBefore(today.plusDays(7))) {
            price = price.multiply(BigDecimal.valueOf(1.15));
        }
        return price;
    }
}
