package com.lifelink.dto.response;

import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String city;
    private BloodGroup bloodGroup;
    private Integer age;
    private Role role;
    private boolean contactVisible;
}
