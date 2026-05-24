package com.kannan.project.DeskHub.dto;

import com.kannan.project.DeskHub.Entity.enums.Gender;
import lombok.Data;

// Was GuestDto
@Data
public class TeamMemberDto {
    private Long id;
    private String name;
    private Gender gender;
    private Integer age;
}
