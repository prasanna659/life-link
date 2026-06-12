package com.lifelink.service;

import com.lifelink.dto.request.DonorUpdateRequest;
import com.lifelink.dto.response.DonorResponse;
import com.lifelink.dto.response.PagedResponse;
import com.lifelink.entity.Donor;
import com.lifelink.entity.User;
import com.lifelink.exception.ApiException;
import com.lifelink.model.enums.AuditAction;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.Role;
import com.lifelink.repository.DonorRepository;
import com.lifelink.repository.UserRepository;
import com.lifelink.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonorService {

    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuditService auditService;

    public PagedResponse<DonorResponse> searchDonors(BloodGroup bloodGroup, String city, Pageable pageable) {
        Page<User> users = userRepository.findByRole(Role.DONOR, pageable);
        List<DonorResponse> content = users.getContent().stream()
                .filter(u -> bloodGroup == null || u.getBloodGroup() == bloodGroup)
                .filter(u -> city == null || city.isBlank() || u.getCity().equalsIgnoreCase(city))
                .map(u -> {
                    Donor donor = donorRepository.findByUserId(u.getId()).orElse(null);
                    if (donor == null) return null;
                    Long viewerId = SecurityUtils.getCurrentUserId();
                    Role viewerRole = SecurityUtils.getCurrentRole();
                    if (viewerId == null) {
                        return userMapper.toPublicDonorResponse(donor, u);
                    }
                    return userMapper.toDonorResponse(donor, u, viewerId, viewerRole);
                })
                .filter(r -> r != null)
                .toList();

        return PagedResponse.<DonorResponse>builder()
                .content(content)
                .page(users.getNumber())
                .size(users.getSize())
                .totalElements(users.getTotalElements())
                .totalPages(users.getTotalPages())
                .build();
    }

    public DonorResponse getDonor(Long id) {
        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new ApiException("Donor not found", HttpStatus.NOT_FOUND));
        User user = userRepository.findById(donor.getUserId())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Long viewerId = SecurityUtils.getCurrentUserId();
        Role viewerRole = SecurityUtils.getCurrentRole();

        if (viewerRole == Role.ADMIN) {
            auditService.log(AuditAction.ADMIN_VIEW_DONOR, viewerId, donor.getId(), "donors");
        }

        if (viewerId == null) {
            return userMapper.toPublicDonorResponse(donor, user);
        }
        return userMapper.toDonorResponse(donor, user, viewerId, viewerRole);
    }

    @Transactional
    public DonorResponse updateDonor(Long id, DonorUpdateRequest request) {
        Donor donor = donorRepository.findById(id)
                .orElseThrow(() -> new ApiException("Donor not found", HttpStatus.NOT_FOUND));
        Long currentUserId = SecurityUtils.getCurrentUserId();

        if (!donor.getUserId().equals(currentUserId) && !SecurityUtils.isAdmin()) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }

        if (request.getMedicalNotes() != null) {
            if (!donor.getUserId().equals(currentUserId)) {
                throw new ApiException("Only donor can update medical notes", HttpStatus.FORBIDDEN);
            }
            donor.setMedicalNotes(request.getMedicalNotes());
            auditService.log(AuditAction.MEDICAL_NOTES_UPDATE, currentUserId, donor.getId(), "donors");
        }
        if (request.getAvailable() != null) {
            donor.setAvailable(request.getAvailable());
        }

        donorRepository.save(donor);
        User user = userRepository.findById(donor.getUserId()).orElseThrow();
        return userMapper.toDonorResponse(donor, user, currentUserId, SecurityUtils.getCurrentRole());
    }

    @Transactional
    public DonorResponse toggleAvailability(Long id, boolean available) {
        DonorUpdateRequest req = new DonorUpdateRequest();
        req.setAvailable(available);
        return updateDonor(id, req);
    }
}
