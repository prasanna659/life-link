package com.lifelink.controller;

import com.lifelink.dto.response.DonorResponse;
import com.lifelink.dto.response.PagedResponse;
import com.lifelink.entity.Announcement;
import com.lifelink.entity.AuditLog;
import com.lifelink.entity.BloodRequest;
import com.lifelink.repository.AnnouncementRepository;
import com.lifelink.security.SecurityUtils;
import com.lifelink.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AnnouncementRepository announcementRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/donors")
    public ResponseEntity<PagedResponse<DonorResponse>> donors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getDonors(PageRequest.of(page, size)));
    }

    @GetMapping("/requests")
    public ResponseEntity<Page<BloodRequest>> requests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getRequests(PageRequest.of(page, size)));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<Page<AuditLog>> auditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.getAuditLogs(PageRequest.of(page, size)));
    }

    @PostMapping("/announcements")
    public ResponseEntity<Announcement> postAnnouncement(@RequestBody Map<String, Object> body) {
        Announcement announcement = Announcement.builder()
                .title((String) body.get("title"))
                .content((String) body.get("content"))
                .urgent(Boolean.TRUE.equals(body.get("urgent")))
                .postedBy(SecurityUtils.getCurrentUserId())
                .build();
        return ResponseEntity.ok(announcementRepository.save(announcement));
    }
}
