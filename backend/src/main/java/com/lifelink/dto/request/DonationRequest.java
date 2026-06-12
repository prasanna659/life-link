package com.lifelink.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DonationRequest {

    @NotNull
    private Long donorId;

    private Long requestId;

    @Min(1)
    private int units = 1;
}
