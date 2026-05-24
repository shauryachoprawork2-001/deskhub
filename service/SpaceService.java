package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.dto.SpaceDto;
import com.kannan.project.DeskHub.dto.SpaceInfoDto;
import com.kannan.project.DeskHub.dto.SpaceInfoRequestDto;
import java.util.List;

public interface SpaceService {
    SpaceDto createNewSpace(SpaceDto spaceDto);
    SpaceDto getSpaceById(Long id);
    SpaceDto updateSpaceById(Long id, SpaceDto spaceDto);
    void deleteSpaceById(Long id);
    void activateSpace(Long spaceId);
    SpaceInfoDto getSpaceInfoById(Long spaceId, SpaceInfoRequestDto requestDto);
    List<SpaceDto> getAllSpaces();
}
