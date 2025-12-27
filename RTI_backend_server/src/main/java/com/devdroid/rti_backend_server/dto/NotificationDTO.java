package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private Long notificationId;
    private Long memberId;
    private String memberName;
    private String title;
    private String message;
    private String status;
    private LocalDateTime sentAt;
    private Long eventId;
    private String eventName;
    private String deliveryChannel;
}

