package com.kannan.project.DeskHub.strategy;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PricingService {

    public BigDecimal calculateDynamicPricing(DeskInventory inventory) {
        PricingStrategy strategy = new BasePricingStrategy();
        strategy = new SurgePricingStrategy(strategy);
        strategy = new OccupancyPricingStrategy(strategy);
        strategy = new UrgencyPricingStrategy(strategy);
        strategy = new HolidayPricingStrategy(strategy);
        return strategy.calculatePrice(inventory);
    }

    public BigDecimal calculateTotalPrice(List<DeskInventory> inventoryList) {
        return inventoryList.stream()
                .map(this::calculateDynamicPricing)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
