package com.kannan.project.DeskHub.strategy;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePrice(DeskInventory inventory);
}
