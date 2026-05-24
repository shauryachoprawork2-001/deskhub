package com.kannan.project.DeskHub.Controllers;

import com.kannan.project.DeskHub.dto.ProfileUpdateRequestDto;
import com.kannan.project.DeskHub.dto.ReservationDto;
import com.kannan.project.DeskHub.dto.TeamMemberDto;
import com.kannan.project.DeskHub.dto.UserDto;
import com.kannan.project.DeskHub.service.ReservationService;
import com.kannan.project.DeskHub.service.TeamMemberService;
import com.kannan.project.DeskHub.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ReservationService reservationService;
    private final TeamMemberService teamMemberService;

    @PatchMapping("/profile")
    @Operation(summary = "Update profile", tags = {"Profile"})
    public ResponseEntity<Void> updateProfile(@RequestBody ProfileUpdateRequestDto dto) {
        userService.updateProfile(dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    @Operation(summary = "Get my profile", tags = {"Profile"})
    public ResponseEntity<UserDto> getMyProfile() {
        return ResponseEntity.ok(userService.getMyProfile());
    }

    @GetMapping("/myReservations")
    @Operation(summary = "Get all my reservations", tags = {"Profile"})
    public ResponseEntity<List<ReservationDto>> getMyReservations() {
        return ResponseEntity.ok(reservationService.getMyReservations());
    }

    @GetMapping("/teamMembers")
    @Operation(summary = "Get all my saved team members", tags = {"Team Members"})
    public ResponseEntity<List<TeamMemberDto>> getAllTeamMembers() {
        return ResponseEntity.ok(teamMemberService.getAllTeamMembers());
    }

    @PostMapping("/teamMembers")
    @Operation(summary = "Add a new team member", tags = {"Team Members"})
    public ResponseEntity<TeamMemberDto> addTeamMember(@RequestBody TeamMemberDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teamMemberService.addNewTeamMember(dto));
    }

    @PutMapping("/teamMembers/{memberId}")
    @Operation(summary = "Update a team member", tags = {"Team Members"})
    public ResponseEntity<Void> updateTeamMember(@PathVariable Long memberId, @RequestBody TeamMemberDto dto) {
        teamMemberService.updateTeamMember(memberId, dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/teamMembers/{memberId}")
    @Operation(summary = "Remove a team member", tags = {"Team Members"})
    public ResponseEntity<Void> deleteTeamMember(@PathVariable Long memberId) {
        teamMemberService.deleteTeamMember(memberId);
        return ResponseEntity.noContent().build();
    }
}
