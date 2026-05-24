package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.DeskType;
import com.kannan.project.DeskHub.dto.DeskInventoryDto;
import com.kannan.project.DeskHub.dto.SpacePriceResponseDto;
import com.kannan.project.DeskHub.dto.SpaceSearchRequest;
import com.kannan.project.DeskHub.dto.UpdateInventoryRequestDto;
import org.springframework.data.domain.Page;
import java.util.List;

public interface DeskInventoryService {
    void initializeDeskTypeForAYear(DeskType deskType);
    void deleteAllInventories(DeskType deskType);
    Page<SpacePriceResponseDto> searchSpaces(SpaceSearchRequest searchRequest);
    List<DeskInventoryDto> getAllInventoryByDeskType(Long deskTypeId);
    void updateInventory(Long deskTypeId, UpdateInventoryRequestDto requestDto);
}
