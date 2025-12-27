package com.devdroid.rti_backend_server.controller.auth;

import com.devdroid.rti_backend_server.entity.StaffStatus;
import com.devdroid.rti_backend_server.repository.EventStaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component("eventStaffAuth")
@RequiredArgsConstructor
public class EventStaffAuth {

    private final EventStaffRepository repository;

    public boolean hasAccess(Long eventId, String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;

        try {
            Long userId = getUserIdFromAuthentication(auth);
            if (userId == null) return false;

            return repository.findByEvent_EventIdAndStaff_UserId(eventId, userId)
                .filter(es -> es.getStatus() == StaffStatus.ACTIVE)
                .filter(es -> es.getStaffRole().name().equals(role))
                .isPresent();
        } catch (Exception e) {
            return false;
        }
    }

    private Long getUserIdFromAuthentication(Authentication auth) {
        // Get userId from request attributes set by JWT filter
        try {
            ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();

            return (Long) request.getAttribute("userId");
        } catch (Exception e) {
            return null;
        }
    }
}
