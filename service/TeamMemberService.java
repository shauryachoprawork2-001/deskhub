package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.dto.TeamMemberDto;
import java.util.List;

public interface TeamMemberService {
    List<TeamMemberDto> getAllTeamMembers();
    TeamMemberDto addNewTeamMember(TeamMemberDto dto);
    void updateTeamMember(Long memberId, TeamMemberDto dto);
    void deleteTeamMember(Long memberId);
}
