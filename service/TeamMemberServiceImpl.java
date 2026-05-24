package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.TeamMember;
import com.kannan.project.DeskHub.Entity.User;
import com.kannan.project.DeskHub.dto.TeamMemberDto;
import com.kannan.project.DeskHub.repository.TeamMemberRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static com.kannan.project.DeskHub.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamMemberServiceImpl implements TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<TeamMemberDto> getAllTeamMembers() {
        User user = getCurrentUser();
        log.info("Fetching all team members for user with id: {}", user.getId());
        return teamMemberRepository.findByUser(user).stream()
                .map(m -> modelMapper.map(m, TeamMemberDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public TeamMemberDto addNewTeamMember(TeamMemberDto dto) {
        log.info("Adding new team member: {}", dto.getName());
        User user = getCurrentUser();
        TeamMember member = modelMapper.map(dto, TeamMember.class);
        member.setUser(user);
        TeamMember saved = teamMemberRepository.save(member);
        log.info("Team member added with ID: {}", saved.getId());
        return modelMapper.map(saved, TeamMemberDto.class);
    }

    @Override
    public void updateTeamMember(Long memberId, TeamMemberDto dto) {
        log.info("Updating team member with ID: {}", memberId);
        TeamMember member = teamMemberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Team member not found"));

        User user = getCurrentUser();
        if (!user.equals(member.getUser())) {
            throw new AccessDeniedException("You are not the owner of this team member");
        }

        modelMapper.map(dto, member);
        member.setUser(user);
        member.setId(memberId);
        teamMemberRepository.save(member);
        log.info("Team member with ID: {} updated successfully", memberId);
    }

    @Override
    public void deleteTeamMember(Long memberId) {
        log.info("Deleting team member with ID: {}", memberId);
        TeamMember member = teamMemberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Team member not found"));

        User user = getCurrentUser();
        if (!user.equals(member.getUser())) {
            throw new AccessDeniedException("You are not the owner of this team member");
        }

        teamMemberRepository.deleteById(memberId);
        log.info("Team member with ID: {} deleted successfully", memberId);
    }
}
