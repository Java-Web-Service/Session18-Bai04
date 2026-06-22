package com.bai04.service;

import com.bai04.dto.UserResponse;
import com.bai04.entity.User;
import com.bai04.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserInfo(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin tài khoản!"));
        return new UserResponse(user.getId(), user.getPhone(), user.getEmail(), user.getRole());
    }

    @Transactional
    public UserResponse updateUserRole(Long userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng có ID: " + userId));

        String formattedRole = newRole.toUpperCase().trim();
        if (!formattedRole.startsWith("ROLE_")) {
            formattedRole = "ROLE_" + formattedRole;
        }

        user.setRole(formattedRole);
        User updatedUser = userRepository.save(user);

        return new UserResponse(updatedUser.getId(), updatedUser.getPhone(), updatedUser.getEmail(), updatedUser.getRole());
    }
}