package com.kannan.project.DeskHub.strategy;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

@RequiredArgsConstructor
public class HolidayPricingStrategy implements PricingStrategy {

    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(DeskInventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        // Weekend pricing: coworking spaces are premium on Sat/Sun
        // TODO: integrate a public holidays API (e.g. Calendarific) for full holiday support
        boolean isWeekend = isWeekend(inventory.getDate());
        if (isWeekend) {
            price = price.multiply(BigDecimal.valueOf(1.25));
        }
        return price;
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }
}
