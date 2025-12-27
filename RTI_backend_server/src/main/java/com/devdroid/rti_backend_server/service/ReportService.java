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
public class ReportService {

    private final CheckInRepository checkInRepository;
    private final PaymentRepository paymentRepository;
    private final FoodTrackingRepository foodTrackingRepository;
    private final MemberRepository memberRepository;
    private final EventRepository eventRepository;

    public Map<String, Object> generateAttendanceReport(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }

        Map<String, Object> report = new HashMap<>();

        Long totalRegistrations = memberRepository.countByEvent_EventId(eventId);
        Long totalCheckIns = checkInRepository.countByEvent_EventId(eventId);
        Long memberCheckIns = checkInRepository.countByEvent_EventIdAndMemberIsNotNull(eventId);
        Long guestCheckIns = checkInRepository.countByEvent_EventIdAndGuestIsNotNull(eventId);

        report.put("totalRegistrations", totalRegistrations);
        report.put("totalCheckIns", totalCheckIns);
        report.put("memberCheckIns", memberCheckIns);
        report.put("guestCheckIns", guestCheckIns);
        report.put("attendanceRate", totalRegistrations > 0 ?
            (totalCheckIns * 100.0 / totalRegistrations) : 0);

        return report;
    }

    public Map<String, Object> generatePaymentReport(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }

        Map<String, Object> report = new HashMap<>();

        Long totalMembers = memberRepository.countByEvent_EventId(eventId);
        Long paidMembers = memberRepository.countByEvent_EventIdAndPaymentStatus(eventId, "PAID");
        Long pendingMembers = memberRepository.countByEvent_EventIdAndPaymentStatus(eventId, "PENDING");

        // Calculate total revenue
        Double totalRevenue = paymentRepository.sumAmountByEvent_EventId(eventId);

        report.put("totalMembers", totalMembers);
        report.put("paidMembers", paidMembers);
        report.put("pendingMembers", pendingMembers);
        report.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        report.put("paymentCompletionRate", totalMembers > 0 ?
            (paidMembers * 100.0 / totalMembers) : 0);

        return report;
    }

    public Map<String, Object> generateFoodUsageReport(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }

        Map<String, Object> report = new HashMap<>();

        Long totalFoodScans = foodTrackingRepository.countByEvent_EventId(eventId);
        Long memberFoodScans = foodTrackingRepository.countByEvent_EventIdAndMemberIsNotNull(eventId);
        Long guestFoodScans = foodTrackingRepository.countByEvent_EventIdAndGuestIsNotNull(eventId);

        report.put("totalFoodScans", totalFoodScans);
        report.put("memberFoodScans", memberFoodScans);
        report.put("guestFoodScans", guestFoodScans);

        return report;
    }
}

