package com.lifelink.service;

import com.lifelink.entity.Notification;
import com.lifelink.exception.ApiException;
import com.lifelink.repository.NotificationRepository;
import com.lifelink.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification createNotification(Long userId, String message) {
        return notificationRepository.save(Notification.builder()
                .userId(userId)
                .message(message)
                .build());
    }

    public Page<Notification> getNotifications(Long userId, Pageable pageable) {
        if (!userId.equals(SecurityUtils.getCurrentUserId()) && !SecurityUtils.isAdmin()) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        return notificationRepository.findByUserId(userId, pageable);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ApiException("Notification not found", HttpStatus.NOT_FOUND));
        if (!notification.getUserId().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllRead(Long userId) {
        if (!userId.equals(SecurityUtils.getCurrentUserId())) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        notificationRepository.markAllRead(userId);
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void purgeOldNotifications() {
        notificationRepository.deleteByCreatedAtBefore(LocalDateTime.now().minusDays(90));
    }
}
