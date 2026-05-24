package com.kannan.project.DeskHub.Controllers;

import com.kannan.project.DeskHub.dto.DeskTypeDto;
import com.kannan.project.DeskHub.service.DeskTypeService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// Was RoomAdminController
@RestController
@RequestMapping("/admin/spaces/{spaceId}/deskTypes")
@RequiredArgsConstructor
public class DeskTypeAdminController {

    private final DeskTypeService deskTypeService;

    @PostMapping
    @Operation(summary = "Create a new desk type in a space", tags = {"Admin Desk Types"})
    public ResponseEntity<DeskTypeDto> createDeskType(@PathVariable Long spaceId,
                                                      @RequestBody DeskTypeDto deskTypeDto) {
        return new ResponseEntity<>(deskTypeService.createNewDeskType(spaceId, deskTypeDto), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all desk types in a space", tags = {"Admin Desk Types"})
    public ResponseEntity<List<DeskTypeDto>> getAllDeskTypes(@PathVariable Long spaceId) {
        return ResponseEntity.ok(deskTypeService.getAllDeskTypesInSpace(spaceId));
    }

    @GetMapping("/{deskTypeId}")
    @Operation(summary = "Get a desk type by ID", tags = {"Admin Desk Types"})
    public ResponseEntity<DeskTypeDto> getDeskTypeById(@PathVariable Long spaceId,
                                                       @PathVariable Long deskTypeId) {
        return ResponseEntity.ok(deskTypeService.getDeskTypeById(deskTypeId));
    }

    @PutMapping("/{deskTypeId}")
    @Operation(summary = "Update a desk type", tags = {"Admin Desk Types"})
    public ResponseEntity<DeskTypeDto> updateDeskType(@PathVariable Long spaceId,
                                                      @PathVariable Long deskTypeId,
                                                      @RequestBody DeskTypeDto deskTypeDto) {
        return ResponseEntity.ok(deskTypeService.updateDeskTypeById(spaceId, deskTypeId, deskTypeDto));
    }

    @DeleteMapping("/{deskTypeId}")
    @Operation(summary = "Delete a desk type", tags = {"Admin Desk Types"})
    public ResponseEntity<Void> deleteDeskType(@PathVariable Long spaceId,
                                               @PathVariable Long deskTypeId) {
        deskTypeService.deleteDeskTypeById(deskTypeId);
        return ResponseEntity.noContent().build();
    }
}
