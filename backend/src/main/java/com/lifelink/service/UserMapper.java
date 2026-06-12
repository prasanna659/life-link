package com.lifelink.service;

import com.lifelink.dto.response.DonorResponse;
import com.lifelink.dto.response.UserResponse;
import com.lifelink.entity.Donor;
import com.lifelink.entity.User;
import com.lifelink.model.enums.Role;
import com.lifelink.security.SecurityUtils;
import com.lifelink.util.DataMaskingUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class UserMapper {

    public UserResponse toUserResponse(User user, Long viewerId, Role viewerRole) {
        boolean isOwner = viewerId != null && viewerId.equals(user.getId());
        boolean isAdmin = viewerRole == Role.ADMIN;

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(isOwner ? user.getEmail() : null)
                .phone(maskPhone(user.getPhone(), user, viewerId, viewerRole))
                .city(user.getCity())
                .bloodGroup(user.getBloodGroup())
                .age(showAge(user, isOwner, isAdmin))
                .role(user.getRole())
                .contactVisible(user.isContactVisible())
                .build();
    }

    public DonorResponse toDonorResponse(Donor donor, User user, Long viewerId, Role viewerRole) {
        boolean isOwner = viewerId != null && viewerId.equals(user.getId());
        boolean isAdmin = viewerRole == Role.ADMIN;

        return DonorResponse.builder()
                .id(donor.getId())
                .userId(user.getId())
                .name(user.getName())
                .city(user.getCity())
                .bloodGroup(user.getBloodGroup())
                .phone(maskPhone(user.getPhone(), user, viewerId, viewerRole))
                .age(showAge(user, isOwner, isAdmin))
                .available(donor.isAvailable())
                .lastDonation(donor.getLastDonation())
                .totalDonations(donor.getTotalDonations())
                .medicalNotes(isOwner ? donor.getMedicalNotes() : null)
                .eligible(isEligible(user, donor))
                .badges(calculateBadges(donor.getTotalDonations()))
                .build();
    }

    public DonorResponse toPublicDonorResponse(Donor donor, User user) {
        return DonorResponse.builder()
                .id(donor.getId())
                .userId(user.getId())
                .name(user.getName())
                .city(user.getCity())
                .bloodGroup(user.getBloodGroup())
                .available(donor.isAvailable())
                .totalDonations(donor.getTotalDonations())
                .badges(calculateBadges(donor.getTotalDonations()))
                .build();
    }

    private String maskPhone(String phone, User user, Long viewerId, Role viewerRole) {
        if (phone == null) return null;
        boolean isOwner = viewerId != null && viewerId.equals(user.getId());
        if (isOwner) return phone;
        if (viewerRole == Role.ADMIN) return DataMaskingUtil.maskPhone(phone);
        if (viewerId != null && user.isContactVisible()) return phone;
        return DataMaskingUtil.maskPhone(phone);
    }

    private Integer showAge(User user, boolean isOwner, boolean isAdmin) {
        if (user.getAge() == null) return null;
        try {
            int age = Integer.parseInt(user.getAge());
            if (isOwner || isAdmin) return age;
            return null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public boolean isEligible(User user, Donor donor) {
        try {
            int age = Integer.parseInt(user.getAge());
            if (age < 18) return false;
        } catch (NumberFormatException e) {
            return false;
        }
        if (donor.getLastDonation() == null) return true;
        return ChronoUnit.DAYS.between(donor.getLastDonation(), LocalDate.now()) > 56;
    }

    public List<String> calculateBadges(int totalDonations) {
        List<String> badges = new ArrayList<>();
        if (totalDonations >= 1) badges.add("First Drop");
        if (totalDonations >= 5) badges.add("Life Saver");
        if (totalDonations >= 10) badges.add("Hero Donor");
        if (totalDonations >= 25) badges.add("Platinum Donor");
        return badges;
    }
}
