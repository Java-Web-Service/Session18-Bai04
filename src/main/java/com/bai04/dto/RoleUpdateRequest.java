package com.bai04.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RoleUpdateRequest {
    @NotBlank(message = "Quyền cấp phát không được để trống")
    @Pattern(regexp = "^(ROLE_USER|ROLE_STAFF|ROLE_ADMIN)$", message = "Tên quyền cấp phát không hợp lệ")
    private String role;
}