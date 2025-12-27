package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.FeedbackDTO;
import com.devdroid.rti_backend_server.entity.Feedback;
import com.devdroid.rti_backend_server.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public List<FeedbackDTO> getEventFeedback(Long eventId) {
        List<Feedback> feedbackList = feedbackRepository.findByEvent_EventId(eventId);

        return feedbackList.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private FeedbackDTO convertToDTO(Feedback feedback) {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setFeedbackId(feedback.getFeedbackId());
        dto.setEventId(feedback.getEvent().getEventId());
        dto.setUserId(feedback.getUser().getUserId());
        dto.setRating(feedback.getRating());
        dto.setFeedbackText(feedback.getFeedbackText());
        dto.setSubmittedAt(feedback.getSubmittedAt());

        return dto;
    }
}
