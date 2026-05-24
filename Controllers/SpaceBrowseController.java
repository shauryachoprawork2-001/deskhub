package com.kannan.project.DeskHub.Controllers;

import com.kannan.project.DeskHub.dto.SpaceInfoDto;
import com.kannan.project.DeskHub.dto.SpaceInfoRequestDto;
import com.kannan.project.DeskHub.dto.SpacePriceResponseDto;
import com.kannan.project.DeskHub.dto.SpaceSearchRequest;
import com.kannan.project.DeskHub.service.DeskInventoryService;
import com.kannan.project.DeskHub.service.SpaceService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/spaces")
@RequiredArgsConstructor
public class SpaceBrowseController {

    private final DeskInventoryService deskInventoryService;
    private final SpaceService spaceService;

    @GetMapping("/search")
    @Operation(summary = "Search coworking spaces", tags = {"Browse Spaces"})
    public ResponseEntity<Page<SpacePriceResponseDto>> searchSpaces(
            @RequestParam String city,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam Integer desksCount,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "9") Integer size
    ) {
        SpaceSearchRequest request = new SpaceSearchRequest();
        request.setCity(city);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setDesksCount(desksCount);
        request.setPage(page);
        request.setSize(size);
        return ResponseEntity.ok(deskInventoryService.searchSpaces(request));
    }

    @GetMapping("/{spaceId}/info")
    @Operation(summary = "Get space details with desk pricing", tags = {"Browse Spaces"})
    public ResponseEntity<SpaceInfoDto> getSpaceInfo(
            @PathVariable Long spaceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam Long desksCount
    ) {
        SpaceInfoRequestDto requestDto = new SpaceInfoRequestDto();
        requestDto.setStartDate(startDate);
        requestDto.setEndDate(endDate);
        requestDto.setDesksCount(desksCount);
        return ResponseEntity.ok(spaceService.getSpaceInfoById(spaceId, requestDto));
    }
}
