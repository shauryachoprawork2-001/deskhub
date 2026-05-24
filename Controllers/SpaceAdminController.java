package com.kannan.project.DeskHub.Controllers;

import com.kannan.project.DeskHub.dto.ReservationDto;
import com.kannan.project.DeskHub.dto.SpaceDto;
import com.kannan.project.DeskHub.dto.SpaceReportDto;
import com.kannan.project.DeskHub.service.ReservationService;
import com.kannan.project.DeskHub.service.SpaceService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

// Was HotelController
@RestController
@RequestMapping("/admin/spaces")
@RequiredArgsConstructor
@Slf4j
public class SpaceAdminController {

    private final SpaceService spaceService;
    private final ReservationService reservationService;

    @PostMapping
    @Operation(summary = "Create a new coworking space", tags = {"Admin Space"})
    public ResponseEntity<SpaceDto> createSpace(@RequestBody SpaceDto spaceDto) {
        return new ResponseEntity<>(spaceService.createNewSpace(spaceDto), HttpStatus.CREATED);
    }

    @GetMapping("/{spaceId}")
    @Operation(summary = "Get a space by ID", tags = {"Admin Space"})
    public ResponseEntity<SpaceDto> getSpaceById(@PathVariable Long spaceId) {
        return ResponseEntity.ok(spaceService.getSpaceById(spaceId));
    }

    @PutMapping("/{spaceId}")
    @Operation(summary = "Update a space", tags = {"Admin Space"})
    public ResponseEntity<SpaceDto> updateSpace(@PathVariable Long spaceId, @RequestBody SpaceDto spaceDto) {
        return ResponseEntity.ok(spaceService.updateSpaceById(spaceId, spaceDto));
    }

    @DeleteMapping("/{spaceId}")
    @Operation(summary = "Delete a space", tags = {"Admin Space"})
    public ResponseEntity<Void> deleteSpace(@PathVariable Long spaceId) {
        spaceService.deleteSpaceById(spaceId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{spaceId}/activate")
    @Operation(summary = "Activate a space (starts inventory generation)", tags = {"Admin Space"})
    public ResponseEntity<Void> activateSpace(@PathVariable Long spaceId) {
        spaceService.activateSpace(spaceId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get all my spaces", tags = {"Admin Space"})
    public ResponseEntity<List<SpaceDto>> getAllMySpaces() {
        return ResponseEntity.ok(spaceService.getAllSpaces());
    }

    @GetMapping("/{spaceId}/reservations")
    @Operation(summary = "Get all reservations in a space", tags = {"Admin Reservations"})
    public ResponseEntity<List<ReservationDto>> getAllReservations(@PathVariable Long spaceId) {
        return ResponseEntity.ok(reservationService.getAllReservationsBySpaceId(spaceId));
    }

    @GetMapping("/{spaceId}/reports")
    @Operation(summary = "Revenue report for a space", tags = {"Admin Reservations"})
    public ResponseEntity<SpaceReportDto> getSpaceReport(
            @PathVariable Long spaceId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();
        return ResponseEntity.ok(reservationService.getSpaceReport(spaceId, startDate, endDate));
    }
}
