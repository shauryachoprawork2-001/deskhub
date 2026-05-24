package com.kannan.project.DeskHub.Controllers;

import com.kannan.project.DeskHub.dto.DeskInventoryDto;
import com.kannan.project.DeskHub.dto.UpdateInventoryRequestDto;
import com.kannan.project.DeskHub.service.DeskInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// Was InventoryController
@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class InventoryAdminController {

    private final DeskInventoryService deskInventoryService;

    @GetMapping("/deskTypes/{deskTypeId}")
    @Operation(summary = "Get all inventory for a desk type", tags = {"Admin Inventory"})
    public ResponseEntity<List<DeskInventoryDto>> getAllInventoryByDeskType(@PathVariable Long deskTypeId) {
        return ResponseEntity.ok(deskInventoryService.getAllInventoryByDeskType(deskTypeId));
    }

    @PatchMapping("/deskTypes/{deskTypeId}")
    @Operation(summary = "Update surge factor and availability for a desk type", tags = {"Admin Inventory"})
    public ResponseEntity<Void> updateInventory(@PathVariable Long deskTypeId,
                                                @RequestBody UpdateInventoryRequestDto requestDto) {
        deskInventoryService.updateInventory(deskTypeId, requestDto);
        return ResponseEntity.noContent().build();
    }
}
