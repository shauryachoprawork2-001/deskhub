package com.kannan.project.DeskHub.repository;

import com.kannan.project.DeskHub.Entity.TeamMember;
import com.kannan.project.DeskHub.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByUser(User user);
}
