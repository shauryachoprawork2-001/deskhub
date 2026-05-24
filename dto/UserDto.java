package com.kannan.project.DeskHub.dto;

import com.kannan.project.DeskHub.Entity.enums.Gender;
import com.kannan.project.DeskHub.Entity.enums.Role;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private LocalDate dateOfBirth;
    private Gender gender;
    private Set<Role> roles;
}
