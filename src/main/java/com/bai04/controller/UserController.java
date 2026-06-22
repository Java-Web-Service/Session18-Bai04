package com.bai04.controller;

import com.bai04.dto.RoleUpdateRequest;
import com.bai04.dto.UserResponse;
import com.bai04.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private String getCurrentUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile() {
        String email = getCurrentUserEmail();
        return ResponseEntity.ok(userService.getCurrentUserInfo(email));
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')") // Chỉ ADMIN tối cao mới được vào xốc lại role
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) {
        try {
            UserResponse response = userService.updateUserRole(id, request.getRole());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}