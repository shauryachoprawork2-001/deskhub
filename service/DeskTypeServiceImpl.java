package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.DeskType;
import com.kannan.project.DeskHub.Entity.Space;
import com.kannan.project.DeskHub.Entity.User;
import com.kannan.project.DeskHub.dto.DeskTypeDto;
import com.kannan.project.DeskHub.exception.ResourceNotFoundException;
import com.kannan.project.DeskHub.exception.UnAuthorisedException;
import com.kannan.project.DeskHub.repository.DeskTypeRepository;
import com.kannan.project.DeskHub.repository.SpaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.kannan.project.DeskHub.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeskTypeServiceImpl implements DeskTypeService {

    private final DeskTypeRepository deskTypeRepository;
    private final SpaceRepository spaceRepository;
    private final DeskInventoryService deskInventoryService;
    private final ModelMapper modelMapper;

    @Override
    public DeskTypeDto createNewDeskType(Long spaceId, DeskTypeDto deskTypeDto) {
        log.info("Creating new desk type in space with ID: {}", spaceId);
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + spaceId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(space.getOwner())) {
            throw new UnAuthorisedException("This user does not own the space with id: " + spaceId);
        }

        DeskType deskType = modelMapper.map(deskTypeDto, DeskType.class);
        deskType.setSpace(space);
        deskType = deskTypeRepository.save(deskType);

        if (space.getActive()) {
            deskInventoryService.initializeDeskTypeForAYear(deskType);
        }

        return modelMapper.map(deskType, DeskTypeDto.class);
    }

    @Override
    public List<DeskTypeDto> getAllDeskTypesInSpace(Long spaceId) {
        log.info("Getting all desk types in space with ID: {}", spaceId);
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + spaceId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(space.getOwner())) {
            throw new UnAuthorisedException("This user does not own the space with id: " + spaceId);
        }

        return space.getDeskTypes().stream()
                .map(dt -> modelMapper.map(dt, DeskTypeDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public DeskTypeDto getDeskTypeById(Long deskTypeId) {
        log.info("Getting desk type with ID: {}", deskTypeId);
        DeskType deskType = deskTypeRepository.findById(deskTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("DeskType not found with ID: " + deskTypeId));
        return modelMapper.map(deskType, DeskTypeDto.class);
    }

    @Override
    @Transactional
    public void deleteDeskTypeById(Long deskTypeId) {
        log.info("Deleting desk type with ID: {}", deskTypeId);
        DeskType deskType = deskTypeRepository.findById(deskTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("DeskType not found with ID: " + deskTypeId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(deskType.getSpace().getOwner())) {
            throw new UnAuthorisedException("This user does not own this desk type with id: " + deskTypeId);
        }

        deskInventoryService.deleteAllInventories(deskType);
        deskTypeRepository.deleteById(deskTypeId);
    }

    @Override
    @Transactional
    public DeskTypeDto updateDeskTypeById(Long spaceId, Long deskTypeId, DeskTypeDto deskTypeDto) {
        log.info("Updating desk type with ID: {}", deskTypeId);
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found with ID: " + spaceId));

        User user = getCurrentUser();
        if (!user.equals(space.getOwner())) {
            throw new UnAuthorisedException("This user does not own the space with id: " + spaceId);
        }

        DeskType deskType = deskTypeRepository.findById(deskTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("DeskType not found with ID: " + deskTypeId));

        modelMapper.map(deskTypeDto, deskType);
        deskType.setId(deskTypeId);
        deskType = deskTypeRepository.save(deskType);

        return modelMapper.map(deskType, DeskTypeDto.class);
    }
}
