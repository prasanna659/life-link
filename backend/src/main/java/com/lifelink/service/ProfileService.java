package com.lifelink.service;

import com.lifelink.dto.request.ProfileUpdateRequest;
import com.lifelink.dto.response.UserResponse;
import com.lifelink.entity.User;
import com.lifelink.exception.ApiException;
import com.lifelink.model.enums.AuditAction;
import com.lifelink.repository.UserRepository;
import com.lifelink.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuditService auditService;

    public UserResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        return userMapper.toUserResponse(user, SecurityUtils.getCurrentUserId(), SecurityUtils.getCurrentRole());
    }

    @Transactional
    public UserResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        if (!userId.equals(SecurityUtils.getCurrentUserId())) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        if (request.getName() != null) user.setName(request.getName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getCity() != null) user.setCity(request.getCity());
        if (request.getAge() != null) user.setAge(String.valueOf(request.getAge()));
        if (request.getContactVisible() != null) user.setContactVisible(request.getContactVisible());

        userRepository.save(user);
        auditService.log(AuditAction.PROFILE_UPDATE, userId, userId, "users");
        return userMapper.toUserResponse(user, userId, SecurityUtils.getCurrentRole());
    }
}
