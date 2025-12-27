package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.*;
import com.devdroid.rti_backend_server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class FoodTrackingService {

    private final FoodTrackingRepository foodTrackingRepository;
    private final QrCodeRepository qrCodeRepository;
    private final MemberRepository memberRepository;
    private final GuestRepository guestRepository;
    private final EventRepository eventRepository;
    private final FoodItemTypeRepository foodItemTypeRepository;
    private final EventFoodQuotaRepository eventFoodQuotaRepository;

    // Food & Beverage Tracking (Step 5 & 8)
    public FoodTrackingDTO scanForFood(FoodScanRequestDTO dto) {
        // Verify QR code
        QrCode qrCode = qrCodeRepository.findByQrValue(dto.getQrValue())
                .orElseThrow(() -> new RuntimeException("Invalid QR Code"));

        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        FoodItemType itemType = foodItemTypeRepository.findById(dto.getItemTypeId())
                .orElseThrow(() -> new RuntimeException("Food item type not found"));

        FoodTracking tracking;

        if (qrCode.getReferenceType() == QrCode.ReferenceType.MEMBER) {
            Member member = memberRepository.findById(qrCode.getReferenceId())
                    .orElseThrow(() -> new RuntimeException("Member not found"));

            // Check if member is checked in
            if (!member.getCheckedIn()) {
                throw new RuntimeException("Member not checked in yet");
            }

            // Get or create food tracking
            tracking = foodTrackingRepository
                    .findByMemberMemberIdAndItemTypeItemTypeId(member.getMemberId(), itemType.getItemTypeId())
                    .orElseGet(() -> {
                        FoodTracking newTracking = new FoodTracking();
                        newTracking.setEvent(event);
                        newTracking.setMember(member);
                        newTracking.setItemType(itemType);

                        // Get quota for member type
                        EventFoodQuota quota = eventFoodQuotaRepository
                                .findByEventEventIdAndItemTypeItemTypeIdAndCategory(
                                    event.getEventId(),
                                    itemType.getItemTypeId(),
                                    EventFoodQuota.QuotaCategory.valueOf(member.getMemberType().name())
                                )
                                .orElse(null);

                        newTracking.setAllowedCount(quota != null ? quota.getAllowedCount() : 1);
                        newTracking.setConsumedCount(0);
                        newTracking.setQuota(quota);
                        return newTracking;
                    });

        } else {
            Guest guest = guestRepository.findById(qrCode.getReferenceId())
                    .orElseThrow(() -> new RuntimeException("Guest not found"));

            // Check if guest is checked in
            if (!guest.getCheckedIn()) {
                throw new RuntimeException("Guest not checked in yet");
            }

            // Get or create food tracking for guest
            tracking = foodTrackingRepository
                    .findByGuestGuestIdAndItemTypeItemTypeId(guest.getGuestId(), itemType.getItemTypeId())
                    .orElseGet(() -> {
                        FoodTracking newTracking = new FoodTracking();
                        newTracking.setEvent(event);
                        newTracking.setGuest(guest);
                        newTracking.setItemType(itemType);
                        newTracking.setAllowedCount(guest.getAllowedMeals());
                        newTracking.setConsumedCount(0);
                        return newTracking;
                    });
        }

        // Check quota
        if (tracking.getConsumedCount() >= tracking.getAllowedCount()) {
            throw new RuntimeException("Quota limit reached for this item");
        }

        // Increment consumed count
        tracking.setConsumedCount(tracking.getConsumedCount() + 1);
        tracking.setLastScannedTime(LocalDateTime.now());

        FoodTracking saved = foodTrackingRepository.save(tracking);

        return convertToDTO(saved);
    }

    // Get food tracking for member
    public java.util.List<FoodTrackingDTO> getFoodTrackingByMemberId(Long memberId) {
        return foodTrackingRepository.findByMemberMemberId(memberId).stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    // Get food tracking for event
    public java.util.List<FoodTrackingDTO> getFoodTrackingByEventId(Long eventId) {
        return foodTrackingRepository.findByEventEventId(eventId).stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    private FoodTrackingDTO convertToDTO(FoodTracking tracking) {
        FoodTrackingDTO dto = new FoodTrackingDTO();
        dto.setTrackingId(tracking.getTrackingId());
        dto.setEventId(tracking.getEvent().getEventId());
        dto.setItemTypeId(tracking.getItemType().getItemTypeId());
        dto.setItemTypeName(tracking.getItemType().getName());
        dto.setAllowedCount(tracking.getAllowedCount());
        dto.setConsumedCount(tracking.getConsumedCount());
        dto.setLastScannedTime(tracking.getLastScannedTime());

        if (tracking.getMember() != null) {
            dto.setMemberId(tracking.getMember().getMemberId());
            dto.setMemberName(tracking.getMember().getUser().getUsername());
        }

        if (tracking.getGuest() != null) {
            dto.setGuestId(tracking.getGuest().getGuestId());
            dto.setGuestName(tracking.getGuest().getName());
        }

        if (tracking.getQuota() != null) {
            dto.setQuotaId(tracking.getQuota().getQuotaId());
        }

        return dto;
    }
}

