package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import com.kannan.project.DeskHub.Entity.Space;
import com.kannan.project.DeskHub.Entity.SpaceMinPrice;
import com.kannan.project.DeskHub.repository.DeskInventoryRepository;
import com.kannan.project.DeskHub.repository.SpaceMinPriceRepository;
import com.kannan.project.DeskHub.repository.SpaceRepository;
import com.kannan.project.DeskHub.strategy.PricingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PricingUpdateService {

    private final SpaceRepository spaceRepository;
    private final DeskInventoryRepository deskInventoryRepository;
    private final SpaceMinPriceRepository spaceMinPriceRepository;
    private final PricingService pricingService;

    @Scheduled(cron = "0 0 * * * *")
    public void updatePrices() {
        int page = 0;
        int batchSize = 100;

        while (true) {
            Page<Space> spacePage = spaceRepository.findAll(PageRequest.of(page, batchSize));
            if (spacePage.isEmpty()) break;
            spacePage.getContent().forEach(this::updateSpacePrices);
            page++;
        }
    }

    private void updateSpacePrices(Space space) {
        log.info("Updating prices for space ID: {}", space.getId());
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusYears(1);

        List<DeskInventory> inventoryList = deskInventoryRepository.findBySpaceAndDateBetween(
                space, startDate, endDate);

        updateInventoryPrices(inventoryList);
        updateSpaceMinPrice(space, inventoryList);
    }

    private void updateSpaceMinPrice(Space space, List<DeskInventory> inventoryList) {
        // Compute the cheapest desk price per day across all desk types
        Map<LocalDate, BigDecimal> dailyMinPrices = inventoryList.stream()
                .collect(Collectors.groupingBy(
                        DeskInventory::getDate,
                        Collectors.mapping(DeskInventory::getPrice, Collectors.minBy(Comparator.naturalOrder()))
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().orElse(BigDecimal.ZERO)));

        List<SpaceMinPrice> spaceMinPrices = new ArrayList<>();
        dailyMinPrices.forEach((date, price) -> {
            SpaceMinPrice spaceMinPrice = spaceMinPriceRepository.findBySpaceAndDate(space, date)
                    .orElse(new SpaceMinPrice(space, date));
            spaceMinPrice.setPrice(price);
            spaceMinPrices.add(spaceMinPrice);
        });

        spaceMinPriceRepository.saveAll(spaceMinPrices);
    }

    private void updateInventoryPrices(List<DeskInventory> inventoryList) {
        inventoryList.forEach(inv -> {
            BigDecimal dynamicPrice = pricingService.calculateDynamicPricing(inv);
            inv.setPrice(dynamicPrice);
        });
        deskInventoryRepository.saveAll(inventoryList);
    }
}
