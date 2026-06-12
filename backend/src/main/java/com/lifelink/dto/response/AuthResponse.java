package com.lifelink.dto.response;

import com.lifelink.model.enums.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String accessToken;
    private Long userId;
    private Role role;
    private String name;
}
