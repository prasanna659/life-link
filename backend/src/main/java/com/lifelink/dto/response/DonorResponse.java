package com.lifelink.dto.response;

import com.lifelink.model.enums.BloodGroup;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class DonorResponse {
    private Long id;
    private Long userId;
    private String name;
    private String city;
    private BloodGroup bloodGroup;
    private String phone;
    private Integer age;
    private boolean available;
    private LocalDate lastDonation;
    private int totalDonations;
    private String medicalNotes;
    private boolean eligible;
    private List<String> badges;
}
