package com.lifelink.dto.request;

import lombok.Data;

@Data
public class DonorUpdateRequest {
    private String medicalNotes;
    private Boolean available;
}
