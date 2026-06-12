package com.lifelink.dto.request;

import com.lifelink.model.enums.BloodGroup;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryUpdateRequest {

    @NotBlank
    private String hospitalName;

    @NotBlank
    private String city;

    @NotNull
    private BloodGroup bloodGroup;

    @NotNull
    @Min(0)
    private Integer unitsAvailable;

    private String changeReason;
}
