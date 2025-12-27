package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.*;
import com.devdroid.rti_backend_server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventService {

    private final EventRepository eventRepository;
    private final MemberRepository memberRepository;
    private final GuestRepository guestRepository;
    private final CheckInRepository checkInRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    // Create Event (Admin)
    public EventDTO createEvent(EventCreateDTO dto) {
        Event event = new Event();
        event.setEventName(dto.getEventName());
        event.setDescription(dto.getDescription());
        event.setVenue(dto.getVenue());
        event.setStartDatetime(dto.getStartDatetime());
        event.setEndDatetime(dto.getEndDatetime());
        event.setMaxAttendees(dto.getMaxAttendees());

        Event saved = eventRepository.save(event);
        return convertToDTO(saved);
    }

    // Create Event for EVENT_ADMIN (starts as DRAFT)
    public EventDTO createEventForEventAdmin(EventCreateDTO dto, Long createdById) {
        Event event = new Event();
        event.setEventName(dto.getEventName());
        event.setDescription(dto.getDescription());
        event.setVenue(dto.getVenue());
        event.setStartDatetime(dto.getStartDatetime());
        event.setEndDatetime(dto.getEndDatetime());
        event.setMaxAttendees(dto.getMaxAttendees());
        event.setCreatedBy(userRepository.findById(createdById)
            .orElseThrow(() -> new RuntimeException("User not found")));
        event.setStatus(Event.EventStatus.DRAFT);

        Event saved = eventRepository.save(event);
        return convertToDTO(saved);
    }

    // Update event (only allowed for DRAFT or REJECTED)
    public EventDTO updateEventForEventAdmin(Long eventId, EventCreateDTO dto, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Verify ownership
        if (!event.getCreatedBy().getUserId().equals(userId)) {
            throw new RuntimeException("You can only update events you created");
        }

        // Check status
        if (event.getStatus() != Event.EventStatus.DRAFT &&
            event.getStatus() != Event.EventStatus.REJECTED) {
            throw new RuntimeException("Can only update events in DRAFT or REJECTED status");
        }

        event.setEventName(dto.getEventName());
        event.setDescription(dto.getDescription());
        event.setVenue(dto.getVenue());
        event.setStartDatetime(dto.getStartDatetime());
        event.setEndDatetime(dto.getEndDatetime());
        event.setMaxAttendees(dto.getMaxAttendees());

        Event updated = eventRepository.save(event);
        return convertToDTO(updated);
    }

    // Submit event for approval
    public EventDTO submitEventForApproval(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getCreatedBy().getUserId().equals(userId)) {
            throw new RuntimeException("You can only submit events you created");
        }

        if (event.getStatus() != Event.EventStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT events can be submitted for approval");
        }

        event.setStatus(Event.EventStatus.PENDING_APPROVAL);
        Event updated = eventRepository.save(event);
        return convertToDTO(updated);
    }

    // Cancel event(not used for now)
    public EventDTO cancelEvent(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getCreatedBy().getUserId().equals(userId)) {
            throw new RuntimeException("You can only cancel events you created");
        }

        if (event.getStatus() == Event.EventStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed events");
        }

        event.setStatus(Event.EventStatus.CANCELLED);
        Event updated = eventRepository.save(event);
        return convertToDTO(updated);
    }

    // Get events created by user
    public List<EventDTO> getEventsByCreator(Long userId) {
        return eventRepository.findByCreatedBy_UserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get all events
    public List<EventDTO> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get upcoming events
    public List<EventDTO> getUpcomingEvents() {
        return eventRepository.findUpcomingEvents(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get active events
    public List<EventDTO> getActiveEvents() {
        return eventRepository.findActiveEvents(LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get event by ID
    public EventDTO getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return convertToDTO(event);
    }

    // Get event statistics (Step 6)
    public EventStatsDTO getEventStats(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        EventStatsDTO stats = new EventStatsDTO();
        stats.setEventId(eventId);
        stats.setEventName(event.getEventName());

        // Total registrations (members)
        Long totalMembers = memberRepository.countByEventId(eventId);
        stats.setTotalRegistrations(totalMembers);

        // Total guests
        Long totalGuests = guestRepository.countByEventId(eventId);
        stats.setTotalGuests(totalGuests);

        // Total check-ins
        Long totalCheckIns = checkInRepository.countByEventId(eventId);
        stats.setTotalCheckIns(totalCheckIns);

        // Total revenue
        Double revenue = paymentRepository.getTotalRevenueByEventId(eventId);
        stats.setTotalRevenue(revenue != null ? revenue.longValue() : 0L);

        // Check-in percentage
        Long totalAttendees = totalMembers + totalGuests;
        if (totalAttendees > 0) {
            stats.setCheckInPercentage((int) ((totalCheckIns * 100) / totalAttendees));
        } else {
            stats.setCheckInPercentage(0);
        }

        return stats;
    }

    // Update event
    public EventDTO updateEvent(Long eventId, EventCreateDTO dto) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        event.setEventName(dto.getEventName());
        event.setDescription(dto.getDescription());
        event.setVenue(dto.getVenue());
        event.setStartDatetime(dto.getStartDatetime());
        event.setEndDatetime(dto.getEndDatetime());
        event.setMaxAttendees(dto.getMaxAttendees());

        Event updated = eventRepository.save(event);
        return convertToDTO(updated);
    }

    // Delete event
    public void deleteEvent(Long eventId) {
        eventRepository.deleteById(eventId);
    }

    /**
     * Get upcoming events with pagination
     */
    public Page<EventDTO> getUpcomingEventsPaginated(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        Page<Event> events = eventRepository.findByStartDatetimeAfterAndStatus(
            now,
            Event.EventStatus.APPROVED,
            pageable
        );
        return events.map(this::convertToDTO);
    }

    /**
     * Get all events with pagination and filtering
     */
    public Page<EventDTO> getAllEventsPaginated(Pageable pageable, String status) {
        Page<Event> events;
        if (status != null) {
            events = eventRepository.findByStatus(Event.EventStatus.valueOf(status), pageable);
        } else {
            events = eventRepository.findAll(pageable);
        }
        return events.map(this::convertToDTO);
    }

    /**
     * Search events by name or location
     */
    public Page<EventDTO> searchEvents(String query, Pageable pageable) {
        Page<Event> events = eventRepository.searchByEventNameOrVenueContainingIgnoreCase(query, query, pageable);
        return events.map(this::convertToDTO);
    }

    /**
     * Approve event
     * Changes event status to APPROVED and records the admin who approved it
     */
    public EventDTO approveEvent(Long eventId, Long adminUserId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        // Update event status
        event.setStatus(Event.EventStatus.APPROVED);
        event.setApprovedBy(admin);
        event.setApprovedAt(LocalDateTime.now());

        Event updated = eventRepository.save(event);
        return convertToDTO(updated);
    }

    /**
     * Reject event
     * Changes event status to REJECTED
     */
    public EventDTO rejectEvent(Long eventId, Long adminUserId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        // Update event status
        event.setStatus(Event.EventStatus.REJECTED);
        event.setApprovedBy(admin);
        event.setApprovedAt(LocalDateTime.now());

        Event updated = eventRepository.save(event);
        return convertToDTO(updated);
    }

    private EventDTO convertToDTO(Event event) {
        EventDTO dto = new EventDTO();
        dto.setEventId(event.getEventId());
        dto.setEventName(event.getEventName());
        dto.setDescription(event.getDescription());
        dto.setVenue(event.getVenue());
        dto.setStartDatetime(event.getStartDatetime());
        dto.setEndDatetime(event.getEndDatetime());
        dto.setMaxAttendees(event.getMaxAttendees());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());

        // Add status and creator info
        if (event.getStatus() != null) {
            dto.setStatus(event.getStatus().name());
        }
        if (event.getCreatedBy() != null) {
            dto.setCreatedById(event.getCreatedBy().getUserId());
            dto.setCreatedByName(event.getCreatedBy().getUsername());
        }
        if (event.getApprovedBy() != null) {
            dto.setApprovedById(event.getApprovedBy().getUserId());
            dto.setApprovedByName(event.getApprovedBy().getUsername());
        }
        dto.setApprovedAt(event.getApprovedAt());

        return dto;
    }
}
