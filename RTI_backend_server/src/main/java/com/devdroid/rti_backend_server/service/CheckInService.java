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
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final QrCodeRepository qrCodeRepository;
    private final MemberRepository memberRepository;
    private final GuestRepository guestRepository;
    private final EventRepository eventRepository;
    private final DeviceLogRepository deviceLogRepository;

    // QR Code Verification & Check-in (Step 4)
    public CheckInDTO performCheckIn(CheckInRequestDTO dto) {
        // Verify QR code exists and is active
        QrCode qrCode = qrCodeRepository.findByQrValue(dto.getQrValue())
                .orElseThrow(() -> new RuntimeException("Invalid QR Code"));

        if (!qrCode.getIsActive()) {
            throw new RuntimeException("QR Code is inactive");
        }

        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        CheckIn checkIn = new CheckIn();
        checkIn.setEvent(event);
        checkIn.setQrCode(qrCode);
        checkIn.setCheckinTime(LocalDateTime.now());
        checkIn.setCheckedBy(dto.getCheckedBy());

        // Determine if it's a member or guest
        if (qrCode.getReferenceType() == QrCode.ReferenceType.MEMBER) {
            Member member = memberRepository.findById(qrCode.getReferenceId())
                    .orElseThrow(() -> new RuntimeException("Member not found"));

            // Verify payment status
            if (member.getPaymentStatus() != Member.PaymentStatus.SUCCESS) {
                throw new RuntimeException("Payment not completed");
            }

            // Check if already checked in
            if (member.getCheckedIn()) {
                throw new RuntimeException("Already checked in");
            }

            checkIn.setMember(member);
            member.setCheckedIn(true);
            member.setCheckinTime(LocalDateTime.now());
            memberRepository.save(member);

        } else if (qrCode.getReferenceType() == QrCode.ReferenceType.GUEST) {
            Guest guest = guestRepository.findById(qrCode.getReferenceId())
                    .orElseThrow(() -> new RuntimeException("Guest not found"));

            // Check if already checked in
            if (guest.getCheckedIn()) {
                throw new RuntimeException("Already checked in");
            }

            // Verify main member has paid
            if (guest.getMember().getPaymentStatus() != Member.PaymentStatus.SUCCESS) {
                throw new RuntimeException("Main member payment not completed");
            }

            checkIn.setGuest(guest);
            guest.setCheckedIn(true);
            guest.setCheckinTime(LocalDateTime.now());
            guestRepository.save(guest);
        }

        CheckIn savedCheckIn = checkInRepository.save(checkIn);

        return convertToDTO(savedCheckIn);
    }

    // Get check-ins for an event
    public java.util.List<CheckInDTO> getCheckInsByEventId(Long eventId) {
        return checkInRepository.findByEventEventId(eventId).stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    // Get check-in count for event
    public Long getCheckInCount(Long eventId) {
        return checkInRepository.countByEventId(eventId);
    }

    private CheckInDTO convertToDTO(CheckIn checkIn) {
        CheckInDTO dto = new CheckInDTO();
        dto.setCheckinId(checkIn.getCheckinId());
        dto.setEventId(checkIn.getEvent().getEventId());
        dto.setEventName(checkIn.getEvent().getEventName());
        dto.setCheckinTime(checkIn.getCheckinTime());
        dto.setCheckedBy(checkIn.getCheckedBy());
        dto.setQrId(checkIn.getQrCode().getQrId());

        if (checkIn.getMember() != null) {
            dto.setMemberId(checkIn.getMember().getMemberId());
            dto.setMemberName(checkIn.getMember().getUser().getUsername());
        }

        if (checkIn.getGuest() != null) {
            dto.setGuestId(checkIn.getGuest().getGuestId());
            dto.setGuestName(checkIn.getGuest().getName());
        }

        return dto;
    }
}

