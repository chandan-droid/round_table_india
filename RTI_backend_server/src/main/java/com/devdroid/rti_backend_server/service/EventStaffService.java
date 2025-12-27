package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.*;
import com.devdroid.rti_backend_server.repository.EventRepository;
import com.devdroid.rti_backend_server.repository.EventStaffRepository;
import com.devdroid.rti_backend_server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventStaffService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventStaffRepository eventStaffRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void assignStaffToEvent(
        Long eventId,
        Long staffUserId,
        StaffRole role,
        Long assignedBy
    ) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));

        User staff = userRepository.findById(staffUserId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        if (staff.getRole() != User.UserRole.STAFF) {
            throw new RuntimeException("User is not STAFF");
        }

        if (eventStaffRepository.existsByEvent_EventIdAndStaff_UserId(eventId, staffUserId)) {
            throw new RuntimeException("Staff already assigned to this event");
        }

        EventStaff eventStaff = new EventStaff();
        eventStaff.setEvent(event);
        eventStaff.setStaff(staff);
        eventStaff.setStaffRole(role);
        eventStaff.setStatus(StaffStatus.ACTIVE);
        eventStaff.setAssignedBy(
            userRepository.findById(assignedBy).orElse(null)
        );
        eventStaff.setAssignedAt(LocalDateTime.now());

        eventStaffRepository.save(eventStaff);
    }

    /**
     * Create a new staff user and assign to event
     */
    @Transactional
    public EventStaffDTO createStaffUserAndAssign(Long eventId, StaffCreateDTO dto, Long assignedByUserId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));

        // Check if email or username already exists
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Create new staff user
        User staffUser = new User();
        staffUser.setUsername(dto.getUsername());
        staffUser.setEmail(dto.getEmail());
        staffUser.setPhoneNumber(dto.getPhoneNumber());
        staffUser.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        staffUser.setRole(User.UserRole.STAFF);
        staffUser.setStatus(User.UserStatus.ACTIVE);
        staffUser = userRepository.save(staffUser);

        // Assign to event
        StaffRole staffRole = StaffRole.valueOf(dto.getStaffRole().toUpperCase()); // extract the staff role

        EventStaff eventStaff = new EventStaff();

        eventStaff.setEvent(event);
        eventStaff.setStaff(staffUser);
        eventStaff.setStaffRole(staffRole);
        eventStaff.setStatus(StaffStatus.ACTIVE);
        eventStaff.setRemarks(dto.getRemarks());
        eventStaff.setAssignedBy(userRepository.findById(assignedByUserId).orElse(null));
        eventStaff.setAssignedAt(LocalDateTime.now());

        eventStaff = eventStaffRepository.save(eventStaff);

        return convertToDTO(eventStaff);
    }

    /**
     * Assign existing staff user to event
     */
    @Transactional
    public EventStaffDTO assignExistingStaff(Long eventId, Long staffUserId, StaffAssignDTO dto, Long assignedByUserId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));

        User staff = userRepository.findById(staffUserId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        if (staff.getRole() != User.UserRole.STAFF) {
            throw new RuntimeException("User is not a STAFF member");
        }

        if (eventStaffRepository.existsByEvent_EventIdAndStaff_UserId(eventId, staffUserId)) {
            throw new RuntimeException("Staff already assigned to this event");
        }

        StaffRole staffRole = StaffRole.valueOf(dto.getStaffRole().toUpperCase());
        EventStaff eventStaff = new EventStaff();
        eventStaff.setEvent(event);
        eventStaff.setStaff(staff);
        eventStaff.setStaffRole(staffRole);
        eventStaff.setStatus(StaffStatus.ACTIVE);
        eventStaff.setRemarks(dto.getRemarks());
        eventStaff.setAssignedBy(userRepository.findById(assignedByUserId).orElse(null));
        eventStaff.setAssignedAt(LocalDateTime.now());

        eventStaff = eventStaffRepository.save(eventStaff);

        return convertToDTO(eventStaff);
    }

    /**
     * Update staff role in event
     */
    @Transactional
    public EventStaffDTO updateStaffRole(Long eventId, Long staffUserId, StaffRoleUpdateDTO dto) {
        EventStaff eventStaff = eventStaffRepository.findByEvent_EventIdAndStaff_UserId(eventId, staffUserId)
            .orElseThrow(() -> new RuntimeException("Staff not assigned to this event"));

        if (eventStaff.getStatus() != StaffStatus.ACTIVE) {
            throw new RuntimeException("Cannot update role for inactive staff");
        }

        StaffRole staffRole = StaffRole.valueOf(dto.getStaffRole().toUpperCase());
        eventStaff.setStaffRole(staffRole);
        eventStaff.setRemarks(dto.getRemarks());

        eventStaff = eventStaffRepository.save(eventStaff);

        return convertToDTO(eventStaff);
    }

    public List<EventStaff> getEventStaff(Long eventId) {
        return eventStaffRepository.findByEvent_EventIdAndStatus(eventId, StaffStatus.ACTIVE);
    }

    /**
     * Get all staff assigned to event
     */
    public List<EventStaffDTO> getEventStaffList(Long eventId) {
        List<EventStaff> staffList = eventStaffRepository.findByEvent_EventId(eventId);
        return staffList.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /*
     * Remove staff from event (soft delete)
     */
    @Transactional
    public void removeStaffFromEvent(Long eventId, Long staffUserId) {
        EventStaff eventStaff = eventStaffRepository.findByEvent_EventIdAndStaff_UserId(eventId, staffUserId)
            .orElseThrow(() -> new RuntimeException("Staff not assigned to this event"));

        eventStaff.setStatus(StaffStatus.REMOVED);
        eventStaffRepository.save(eventStaff);
    }

    /*
     * Convert EventStaff entity to DTO
     */
    private EventStaffDTO convertToDTO(EventStaff eventStaff) {
        EventStaffDTO dto = new EventStaffDTO();

        dto.setEventStaffId(eventStaff.getEventStaffId());
        dto.setEventId(eventStaff.getEvent().getEventId());
        dto.setEventName(eventStaff.getEvent().getEventName());

        dto.setStaffUserId(eventStaff.getStaff().getUserId());
        dto.setStaffUsername(eventStaff.getStaff().getUsername());
        dto.setStaffEmail(eventStaff.getStaff().getEmail());
        dto.setStaffPhoneNumber(eventStaff.getStaff().getPhoneNumber());

        dto.setStaffRole(eventStaff.getStaffRole().name());
        dto.setStatus(eventStaff.getStatus().name());
        dto.setRemarks(eventStaff.getRemarks());
        dto.setAssignedAt(eventStaff.getAssignedAt());

        if (eventStaff.getAssignedBy() != null) {
            dto.setAssignedByUserId(eventStaff.getAssignedBy().getUserId());
            dto.setAssignedByUsername(eventStaff.getAssignedBy().getUsername());
        }

        return dto;
    }
}
