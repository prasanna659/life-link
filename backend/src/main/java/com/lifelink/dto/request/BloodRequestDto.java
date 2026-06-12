package com.lifelink.dto.request;

import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.Urgency;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BloodRequestDto {

    @NotNull(message = "Blood group is required")
    private BloodGroup bloodGroup;

    @NotNull(message = "Units are required")
    @Min(value = 1, message = "Units must be at least 1")
    @Max(value = 10, message = "Units must be at most 10")
    private Integer units;

    @NotBlank(message = "Hospital name is required")
    private String hospital;

    @NotBlank(message = "City is required")
    private String city;

    @NotNull(message = "Urgency is required")
    private Urgency urgency;

    @NotNull(message = "Deadline is required")
    @Future(message = "Deadline must be a future date")
    private LocalDate deadline;
}
