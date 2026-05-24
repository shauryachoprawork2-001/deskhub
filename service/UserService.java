package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.User;
import com.kannan.project.DeskHub.dto.ProfileUpdateRequestDto;
import com.kannan.project.DeskHub.dto.UserDto;

public interface UserService {
    User getUserById(Long id);
    void updateProfile(ProfileUpdateRequestDto dto);
    UserDto getMyProfile();
}
