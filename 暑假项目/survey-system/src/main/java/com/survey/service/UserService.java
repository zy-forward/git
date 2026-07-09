package com.survey.service;

import com.survey.dto.ChangePasswordDTO;
import com.survey.dto.LoginDTO;
import com.survey.dto.RegisterDTO;
import com.survey.dto.UpdateProfileDTO;
import com.survey.entity.User;

import java.util.List;
import java.util.Map;

public interface UserService {

    User register(RegisterDTO dto);

    Map<String, Object> login(LoginDTO dto);

    User getUserById(Long userId);

    List<User> getAllUsers();

    User updateProfile(Long userId, UpdateProfileDTO dto);

    void changePassword(Long userId, ChangePasswordDTO dto);

    void deleteUser(Long userId);

    void resetPassword(Long userId, String newPassword);
}
