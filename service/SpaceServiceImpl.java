package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.DeskType;
import com.kannan.project.DeskHub.Entity.Space;
import com.kannan.project.DeskHub.Entity.User;
import com.kannan.project.DeskHub.dto.*;
import com.kannan.project.DeskHub.exception.ResourceNotFoundException;
import com.kannan.project.DeskHub.exception.UnAuthorisedException;
import com.kannan.project.DeskHub.repository.DeskInventoryRepository;
import com.kannan.project.DeskHub.repository.DeskTypeRepository;
import com.kannan.project.DeskHub.repository.SpaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static com.kannan.project.DeskHub.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class SpaceServiceImpl implements SpaceService {

    private final SpaceRepository spaceRepository;
    private final ModelMapper modelMapper;
    private final DeskInventoryService deskInventoryService;
    private final DeskTypeRepository deskTypeRepository;
    private final DeskInventoryRepository deskInventoryRepository;

    @Override
    public SpaceDto createNewSpace(SpaceDto spaceDto) {
        log.info("Creating a new coworking space with name: {}", spaceDto.getName());
        Space space = modelMapper.map(spaceDto, Space.class);
        space.setActive(false);

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        space.setOwner(user);

        space = spaceRepository.save(space);
        log.info("Created new space with ID: {}", space.getId());
        return modelMapper.map(space, SpaceDto.class);
    }

    @Override
    public SpaceDto getSpaceById(Long id) {
        log.info("Getting space with ID: {}", id);
        Space space = spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + id));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(space.getOwner())) {
            throw new UnAuthorisedException("This user does not own the space with id: " + id);
        }

        return modelMapper.map(space, SpaceDto.class);
    }

    @Override
    public SpaceDto updateSpaceById(Long id, SpaceDto spaceDto) {
        log.info("Updating space with ID: {}", id);
        Space space = spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + id));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(space.getOwner())) {
            throw new UnAuthorisedException("This user does not own the space with id: " + id);
        }

        modelMapper.map(spaceDto, space);
        space.setId(id);
        space = spaceRepository.save(space);
        return modelMapper.map(space, SpaceDto.class);
    }

    @Override
    @Transactional
    public void deleteSpaceById(Long id) {
        Space space = spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + id));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(space.getOwner())) {
            throw new UnAuthorisedException("This user does not own the space with id: " + id);
        }

        for (DeskType deskType : space.getDeskTypes()) {
            deskInventoryService.deleteAllInventories(deskType);
            deskTypeRepository.deleteById(deskType.getId());
        }
        spaceRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void activateSpace(Long spaceId) {
        log.info("Activating space with ID: {}", spaceId);
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + spaceId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(space.getOwner())) {
            throw new UnAuthorisedException("This user does not own the space with id: " + spaceId);
        }

        space.setActive(true);

        // Generate one year of inventory for every desk type
        for (DeskType deskType : space.getDeskTypes()) {
            deskInventoryService.initializeDeskTypeForAYear(deskType);
        }
    }

    @Override
    public SpaceInfoDto getSpaceInfoById(Long spaceId, SpaceInfoRequestDto requestDto) {
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + spaceId));

        long daysCount = ChronoUnit.DAYS.between(requestDto.getStartDate(), requestDto.getEndDate()) + 1;

        List<DeskTypePriceDto> priceDtoList = deskInventoryRepository.findDeskTypeAveragePrice(
                spaceId, requestDto.getStartDate(), requestDto.getEndDate(),
                requestDto.getDesksCount(), daysCount);

        List<DeskTypePriceResponseDto> deskTypes = priceDtoList.stream()
                .map(dto -> {
                    DeskTypePriceResponseDto response = modelMapper.map(dto.getDeskType(), DeskTypePriceResponseDto.class);
                    response.setPrice(dto.getPrice());
                    return response;
                })
                .collect(Collectors.toList());

        return new SpaceInfoDto(modelMapper.map(space, SpaceDto.class), deskTypes);
    }

    @Override
    public List<SpaceDto> getAllSpaces() {
        User user = getCurrentUser();
        log.info("Getting all spaces for operator with ID: {}", user.getId());
        return spaceRepository.findByOwner(user).stream()
                .map(s -> modelMapper.map(s, SpaceDto.class))
                .collect(Collectors.toList());
    }
}
