package com.kannan.project.DeskHub.repository;

import com.kannan.project.DeskHub.Entity.Space;
import com.kannan.project.DeskHub.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SpaceRepository extends JpaRepository<Space, Long> {
    List<Space> findByOwner(User owner);
}
