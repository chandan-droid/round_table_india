package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventStatsService {

    private final CheckInRepository checkInRepository;
    private final FoodTrackingRepository foodTrackingRepository;
    private final MemberRepository memberRepository;
    private final EventRepository eventRepository;

    public Map<String, Object> getCheckInStats(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }

        Map<String, Object> stats = new HashMap<>();

        // Total registrations
        Long totalRegistrations = memberRepository.countByEvent_EventId(eventId);

        // Total check-ins
        Long totalCheckIns = checkInRepository.countByEvent_EventId(eventId);

        // Pending check-ins
        Long pendingCheckIns = totalRegistrations - totalCheckIns;

        // Check-ins by type
        Long memberCheckIns = checkInRepository.countByEvent_EventIdAndMemberIsNotNull(eventId);
        Long guestCheckIns = checkInRepository.countByEvent_EventIdAndGuestIsNotNull(eventId);

        stats.put("totalRegistrations", totalRegistrations);
        stats.put("totalCheckIns", totalCheckIns);
        stats.put("pendingCheckIns", pendingCheckIns);
        stats.put("memberCheckIns", memberCheckIns);
        stats.put("guestCheckIns", guestCheckIns);
        stats.put("checkInPercentage", totalRegistrations > 0 ?
            (totalCheckIns * 100.0 / totalRegistrations) : 0);

        return stats;
    }

    public Map<String, Object> getFoodConsumptionStats(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }

        Map<String, Object> stats = new HashMap<>();

        // Total food scans
        Long totalFoodScans = foodTrackingRepository.countByEvent_EventId(eventId);

        // Food scans by type (assuming you have this data)
        stats.put("totalFoodScans", totalFoodScans);
        stats.put("memberFoodScans", foodTrackingRepository.countByEvent_EventIdAndMemberIsNotNull(eventId));
        stats.put("guestFoodScans", foodTrackingRepository.countByEvent_EventIdAndGuestIsNotNull(eventId));

        return stats;
    }
}

