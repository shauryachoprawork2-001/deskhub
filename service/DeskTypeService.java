package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.dto.DeskTypeDto;
import java.util.List;

public interface DeskTypeService {
    DeskTypeDto createNewDeskType(Long spaceId, DeskTypeDto deskTypeDto);
    List<DeskTypeDto> getAllDeskTypesInSpace(Long spaceId);
    DeskTypeDto getDeskTypeById(Long deskTypeId);
    void deleteDeskTypeById(Long deskTypeId);
    DeskTypeDto updateDeskTypeById(Long spaceId, Long deskTypeId, DeskTypeDto deskTypeDto);
}
