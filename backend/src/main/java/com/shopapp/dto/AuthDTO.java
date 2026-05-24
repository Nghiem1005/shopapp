package com.shopapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class AuthDTO {
    /**
     * Request khi đăng nhập - chỉ cần username và password
     */
    @Data
    public static class AuthRequest {
        @NotBlank(message = "Tên đăng nhập không được để trống")
        private String username;

        @NotBlank(message = "Mật khẩu không được để trống")
        private String password;
    }

    /**
     * Response khi đăng nhập - chứa token, username và role
     */
    @Data
    public static class AuthResponse {
        private String token;
        private String username;
        private String role;

        public AuthResponse(String token, String username, String role) {
            this.token = token;
            this.username = username;
            this.role = role;
        }
    }

}
