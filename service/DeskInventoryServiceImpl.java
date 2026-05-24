package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import com.kannan.project.DeskHub.Entity.DeskType;
import com.kannan.project.DeskHub.Entity.User;
import com.kannan.project.DeskHub.dto.*;
import com.kannan.project.DeskHub.exception.ResourceNotFoundException;
import com.kannan.project.DeskHub.repository.DeskInventoryRepository;
import com.kannan.project.DeskHub.repository.DeskTypeRepository;
import com.kannan.project.DeskHub.repository.SpaceMinPriceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static com.kannan.project.DeskHub.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeskInventoryServiceImpl implements DeskInventoryService {

    private final DeskTypeRepository deskTypeRepository;
    private final ModelMapper modelMapper;
    private final DeskInventoryRepository deskInventoryRepository;
    private final SpaceMinPriceRepository spaceMinPriceRepository;

    @Override
    public void initializeDeskTypeForAYear(DeskType deskType) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusYears(1);
        for (; !today.isAfter(endDate); today = today.plusDays(1)) {
            DeskInventory inventory = DeskInventory.builder()
                    .space(deskType.getSpace())
                    .deskType(deskType)
                    .bookedCount(0)
                    .reservedCount(0)
                    .city(deskType.getSpace().getCity())
                    .date(today)
                    .price(deskType.getBasePrice())
                    .surgeFactor(BigDecimal.ONE)
                    .totalCount(deskType.getTotalCount())
                    .closed(false)
                    .build();
            deskInventoryRepository.save(inventory);
        }
    }

    @Override
    public void deleteAllInventories(DeskType deskType) {
        log.info("Deleting all inventories for desk type with id: {}", deskType.getId());
        deskInventoryRepository.deleteByDeskType(deskType);
    }

    @Override
    public Page<SpacePriceResponseDto> searchSpaces(SpaceSearchRequest searchRequest) {
        log.info("Searching spaces in {} from {} to {}", searchRequest.getCity(),
                searchRequest.getStartDate(), searchRequest.getEndDate());

        Pageable pageable = PageRequest.of(searchRequest.getPage(), searchRequest.getSize());
        long dateCount = ChronoUnit.DAYS.between(searchRequest.getStartDate(), searchRequest.getEndDate()) + 1;

        Page<SpacePriceDto> spacePage = spaceMinPriceRepository.findSpacesWithAvailableInventory(
                searchRequest.getCity(), searchRequest.getStartDate(), searchRequest.getEndDate(),
                searchRequest.getDesksCount(), dateCount, pageable);

        return spacePage.map(dto -> {
            SpacePriceResponseDto response = modelMapper.map(dto.getSpace(), SpacePriceResponseDto.class);
            response.setPrice(dto.getPrice());
            return response;
        });
    }

    @Override
    public List<DeskInventoryDto> getAllInventoryByDeskType(Long deskTypeId) {
        log.info("Getting all inventory for desk type with id: {}", deskTypeId);
        DeskType deskType = deskTypeRepository.findById(deskTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("DeskType not found with id: " + deskTypeId));

        User user = getCurrentUser();
        if (!user.equals(deskType.getSpace().getOwner())) {
            throw new AccessDeniedException("You are not the owner of desk type with id: " + deskTypeId);
        }

        return deskInventoryRepository.findByDeskTypeOrderByDate(deskType).stream()
                .map(inv -> modelMapper.map(inv, DeskInventoryDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateInventory(Long deskTypeId, UpdateInventoryRequestDto requestDto) {
        log.info("Updating inventory for desk type id: {} between {} - {}",
                deskTypeId, requestDto.getStartDate(), requestDto.getEndDate());

        DeskType deskType = deskTypeRepository.findById(deskTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("DeskType not found with id: " + deskTypeId));

        User user = getCurrentUser();
        if (!user.equals(deskType.getSpace().getOwner())) {
            throw new AccessDeniedException("You are not the owner of desk type with id: " + deskTypeId);
        }

        deskInventoryRepository.getInventoryAndLockBeforeUpdate(deskTypeId,
                requestDto.getStartDate(), requestDto.getEndDate());

        deskInventoryRepository.updateInventory(deskTypeId, requestDto.getStartDate(),
                requestDto.getEndDate(), requestDto.getClosed(), requestDto.getSurgeFactor());
    }
}
