package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackDTO {
    private Long feedbackId;
    private Long eventId;
    private String eventName;
    private Long userId;
    private String username;
    private Long memberId;
    private Integer rating;
    private String feedbackText;
    private String category;
    private LocalDateTime submittedAt;
}

