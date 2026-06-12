package com.lifelink.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @Size(min = 3)
    private String name;

    @Pattern(regexp = "^[6-9]\\d{9}$")
    private String phone;

    private String city;

    @Min(18)
    @Max(65)
    private Integer age;

    private Boolean contactVisible;
}
