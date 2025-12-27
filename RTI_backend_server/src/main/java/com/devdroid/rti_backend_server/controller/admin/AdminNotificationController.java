package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.Member;
import com.devdroid.rti_backend_server.repository.MemberRepository;
import com.devdroid.rti_backend_server.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ADMIN NOTIFICATION MODULE
 * Bulk notifications and communication
 */
@RestController
@RequestMapping("/admin/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminNotificationController {

    private final NotificationService notificationService;
    private final MemberRepository memberRepository;

    /**
     * Send bulk notification to all event members
     * POST /api/admin/notifications/event/{eventId}/send
     */
    @PostMapping("/event/{eventId}/send")
    public ResponseEntity<ApiResponse<String>> sendBulkNotification(
            @PathVariable Long eventId,
            @RequestParam String title,
            @RequestParam String message) {

        List<Member> members = memberRepository.findByEventEventId(eventId);

        int sent = 0;
        for (Member member : members) {
            NotificationCreateDTO dto = new NotificationCreateDTO();
            dto.setMemberId(member.getMemberId());
            dto.setTitle(title);
            dto.setMessage(message);
            dto.setEventId(eventId);
            dto.setDeliveryChannel("EMAIL");

            notificationService.sendNotification(dto);
            sent++;
        }

        return ResponseEntity.ok(ApiResponse.success(
            String.format("Notification sent to %d members", sent),
            null
        ));
    }
}

