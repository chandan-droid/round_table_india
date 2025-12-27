package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.*;
import com.devdroid.rti_backend_server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final GuestRepository guestRepository;
    private final QrCodeRepository qrCodeRepository;
    private final PriceRuleRepository priceRuleRepository;

    // Member Registration (Step 1)
    public MemberDTO registerMember(MemberRegistrationDTO dto) {
        // Validate user exists
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate event exists
        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Check for duplicate registration
        memberRepository.findByUserUserIdAndEventEventId(dto.getUserId(), dto.getEventId())
                .ifPresent(m -> {
                    throw new RuntimeException("User already registered for this event");
                });

        // Create member
        Member member = new Member();
        member.setUser(user);
        member.setEvent(event);
        member.setMemberType(Member.MemberType.valueOf(dto.getMemberType() != null ? dto.getMemberType() : "PRIMARY"));
        member.setPaymentStatus(Member.PaymentStatus.PENDING);
        member.setCheckedIn(false);

        Member savedMember = memberRepository.save(member);

        return convertToDTO(savedMember);
    }

    // Add Family/Guest Members (Step 7)
    public GuestDTO addGuest(GuestCreateDTO dto) {
        Member mainMember = memberRepository.findById(dto.getMainMemberId())
                .orElseThrow(() -> new RuntimeException("Main member not found"));

        Guest guest = new Guest();
        guest.setMember(mainMember);
        guest.setName(dto.getName());
        guest.setRelationship(dto.getRelationship());
        guest.setAge(dto.getAge());
        guest.setAllowedMeals(dto.getAllowedMeals() != null ? dto.getAllowedMeals() : 1);
        guest.setConsumedMeals(0);
        guest.setCheckedIn(false);

        Guest savedGuest = guestRepository.save(guest);

        // Generate QR Code for guest
        generateQrCodeForGuest(savedGuest);

        return convertGuestToDTO(savedGuest);
    }

    // Get member profile with guests
    public MemberDTO getMemberWithGuests(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));
        return convertToDTO(member);
    }

    // Get all members for a user
    public List<MemberDTO> getMembersByUserId(Long userId) {
        return memberRepository.findByUserUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get guests for a member
    public List<GuestDTO> getGuestsByMemberId(Long memberId) {
        return guestRepository.findByMemberMemberId(memberId).stream()
                .map(this::convertGuestToDTO)
                .collect(Collectors.toList());
    }

    // Generate QR Code after payment success
    public String generateQrCodeForMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        String qrValue = "MEMBER-" + memberId + "-" + UUID.randomUUID();
        member.setQrCode(qrValue);
        memberRepository.save(member);

        // Save to QR Code table
        QrCode qrCode = new QrCode();
        qrCode.setReferenceId(memberId);
        qrCode.setReferenceType(QrCode.ReferenceType.MEMBER);
        qrCode.setQrValue(qrValue);
        qrCode.setIsActive(true);
        qrCodeRepository.save(qrCode);

        return qrValue;
    }

    private void generateQrCodeForGuest(Guest guest) {
        String qrValue = "GUEST-" + guest.getGuestId() + "-" + UUID.randomUUID();
        guest.setQrCode(qrValue);
        guestRepository.save(guest);

        // Save to QR Code table
        QrCode qrCode = new QrCode();
        qrCode.setReferenceId(guest.getGuestId());
        qrCode.setReferenceType(QrCode.ReferenceType.GUEST);
        qrCode.setQrValue(qrValue);
        qrCode.setIsActive(true);
        qrCodeRepository.save(qrCode);
    }

    private MemberDTO convertToDTO(Member member) {
        MemberDTO dto = new MemberDTO();
        dto.setMemberId(member.getMemberId());
        dto.setUserId(member.getUser().getUserId());
        dto.setUsername(member.getUser().getUsername());
        dto.setEmail(member.getUser().getEmail());
        dto.setEventId(member.getEvent().getEventId());
        dto.setEventName(member.getEvent().getEventName());
        dto.setMemberType(member.getMemberType().name());
        dto.setRegistrationDate(member.getRegistrationDate());
        dto.setPaymentStatus(member.getPaymentStatus().name());
        dto.setQrCode(member.getQrCode());
        dto.setCheckedIn(member.getCheckedIn());
        dto.setCheckinTime(member.getCheckinTime());
        dto.setUpdatedAt(member.getUpdatedAt());
        return dto;
    }

    private GuestDTO convertGuestToDTO(Guest guest) {
        GuestDTO dto = new GuestDTO();
        dto.setGuestId(guest.getGuestId());
        dto.setMainMemberId(guest.getMember().getMemberId());
        dto.setName(guest.getName());
        dto.setRelationship(guest.getRelationship());
        dto.setAge(guest.getAge());
        dto.setQrCode(guest.getQrCode());
        dto.setCheckedIn(guest.getCheckedIn());
        dto.setCheckinTime(guest.getCheckinTime());
        dto.setAllowedMeals(guest.getAllowedMeals());
        dto.setConsumedMeals(guest.getConsumedMeals());
        return dto;
    }

    /**
     * Get event members with filters for Event Admin
     */
    public List<MemberDTO> getEventMembers(Long eventId, String paymentStatus, String memberType, Boolean checkedIn) {
        List<Member> members;

        if (paymentStatus != null && memberType != null && checkedIn != null) {
            // All filters
            members = memberRepository.findByEventEventIdAndPaymentStatus(eventId, Member.PaymentStatus.valueOf(paymentStatus))
                    .stream()
                    .filter(m -> m.getMemberType().name().equals(memberType))
                    .filter(m -> m.getCheckedIn().equals(checkedIn))
                    .collect(Collectors.toList());
        } else if (paymentStatus != null) {
            members = memberRepository.findByEventEventIdAndPaymentStatus(eventId, Member.PaymentStatus.valueOf(paymentStatus));
        } else if (memberType != null) {
            members = memberRepository.findByEventEventIdAndMemberType(eventId, Member.MemberType.valueOf(memberType));
        } else if (checkedIn != null) {
            members = memberRepository.findByEventEventIdAndCheckedIn(eventId, checkedIn);
        } else {
            members = memberRepository.findByEventEventId(eventId);
        }

        return members.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get guests for a member (for Event Admin)
     */
    public List<GuestDTO> getMemberGuests(Long memberId) {
        return getGuestsByMemberId(memberId);
    }

    /**
     * Get registration status for a user and event
     */
    public MemberDTO getRegistrationStatus(Long userId, Long eventId) {
        Member member = memberRepository.findByUserUserIdAndEventEventId(userId, eventId)
                .orElseThrow(() -> new RuntimeException("Not registered for this event"));
        return convertToDTO(member);
    }

//    /**
//     * Cancel registration with ownership validation
//     */
//    @Transactional
//    public void cancelRegistration(Long memberId, Long userId) {
//        Member member = memberRepository.findById(memberId)
//                .orElseThrow(() -> new RuntimeException("Registration not found"));
//
//        // Validate ownership
//        if (!member.getUser().getUserId().equals(userId)) {
//            throw new RuntimeException("Access denied");
//        }
//
//        // Check if cancellation is allowed
//        if (member.getPaymentStatus() == Member.PaymentStatus.PAID) {
//            throw new RuntimeException("Cannot cancel paid registration. Please request a refund.");
//        }
//
//        // Soft delete or update status
//        member.setPaymentStatus(Member.PaymentStatus.CANCELLED);
//        memberRepository.save(member);
//    }

    /**
     * Add guest with ownership validation
     */
    public GuestDTO addGuest(GuestCreateDTO dto, Long userId) {
        Member mainMember = memberRepository.findById(dto.getMainMemberId())
                .orElseThrow(() -> new RuntimeException("Main member not found"));

        // Validate ownership
        if (!mainMember.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        Guest guest = new Guest();
        guest.setMember(mainMember);
        guest.setName(dto.getName());
        guest.setRelationship(dto.getRelationship());
        guest.setAge(dto.getAge());
        guest.setAllowedMeals(dto.getAllowedMeals() != null ? dto.getAllowedMeals() : 1);
        guest.setConsumedMeals(0);
        guest.setCheckedIn(false);

        Guest savedGuest = guestRepository.save(guest);
        generateQrCodeForGuest(savedGuest);

        return convertGuestToDTO(savedGuest);
    }

    /**
     * Get guests by member with ownership validation
     */
    public List<GuestDTO> getGuestsByMemberId(Long memberId, Long userId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        // Validate ownership
        if (!member.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        return guestRepository.findByMemberMemberId(memberId).stream()
                .map(this::convertGuestToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all guests for a user across all events
     */
    public List<GuestDTO> getAllGuestsByUserId(Long userId) {
        List<Member> userMembers = memberRepository.findByUserUserId(userId);
        return userMembers.stream()
                .flatMap(member -> guestRepository.findByMemberMemberId(member.getMemberId()).stream())
                .map(this::convertGuestToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update guest with ownership validation
     */
    @Transactional
    public GuestDTO updateGuest(Long guestId, GuestCreateDTO dto, Long userId) {
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new RuntimeException("Guest not found"));

        // Validate ownership
        if (!guest.getMember().getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        guest.setName(dto.getName());
        guest.setRelationship(dto.getRelationship());
        guest.setAge(dto.getAge());
        if (dto.getAllowedMeals() != null) {
            guest.setAllowedMeals(dto.getAllowedMeals());
        }

        Guest updated = guestRepository.save(guest);
        return convertGuestToDTO(updated);
    }

    /**
     * Delete guest with ownership validation
     */
    @Transactional
    public void deleteGuest(Long guestId, Long userId) {
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new RuntimeException("Guest not found"));

        // Validate ownership
        if (!guest.getMember().getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        // Check if guest has already checked in
        if (guest.getCheckedIn()) {
            throw new RuntimeException("Cannot delete guest who has already checked in");
        }

        guestRepository.delete(guest);
    }

    /**
     * Calculate total price for member and guests during registration
     */
    public PriceCalculationDTO calculateTotalPrice(Long memberId, Long userId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        // Validate ownership
        if (!member.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        Event event = member.getEvent();
        List<Guest> guests = guestRepository.findByMemberMemberId(memberId);

        // Get active price rules for the event
        List<PriceRule> priceRules = priceRuleRepository.findByEvent_EventIdAndIsActive(event.getEventId(), true);

        // Calculate member price
        PriceRule memberPriceRule = findPriceRuleForCategory(priceRules, member.getMemberType().name());
        BigDecimal memberPrice = memberPriceRule != null ? memberPriceRule.getBasePrice() : BigDecimal.ZERO;

        // Calculate guest prices
        List<PriceCalculationDTO.GuestPriceDTO> guestPrices = guests.stream()
                .map(guest -> {
                    String guestCategory = determineGuestCategory(guest);
                    PriceRule guestPriceRule = findPriceRuleForCategory(priceRules, guestCategory);
                    BigDecimal guestPrice = guestPriceRule != null ? guestPriceRule.getBasePrice() : BigDecimal.ZERO;

                    return new PriceCalculationDTO.GuestPriceDTO(
                        guest.getGuestId(),
                        guest.getName(),
                        guestPrice,
                        guestCategory
                    );
                })
                .collect(Collectors.toList());

        // Calculate total
        BigDecimal guestTotal = guestPrices.stream()
                .map(PriceCalculationDTO.GuestPriceDTO::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPrice = memberPrice.add(guestTotal);

        return new PriceCalculationDTO(
            event.getEventId(),
            event.getEventName(),
            memberPrice,
            member.getMemberType().name(),
            guestPrices,
            totalPrice,
            "INR"
        );
    }

    /**
     * Calculate total price for member and guests by event (for registration preview)
     */
    public PriceCalculationDTO calculateTotalPriceByEvent(Long eventId, String memberType, List<GuestCreateDTO> guests, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Get active price rules for the event
        List<PriceRule> priceRules = priceRuleRepository.findByEvent_EventIdAndIsActive(event.getEventId(), true);

        // Calculate member price
        PriceRule memberPriceRule = findPriceRuleForCategory(priceRules, memberType);
        BigDecimal memberPrice = memberPriceRule != null ? memberPriceRule.getBasePrice() : BigDecimal.ZERO;

        // Calculate guest prices
        List<PriceCalculationDTO.GuestPriceDTO> guestPrices = guests.stream()
                .map(guest -> {
                    String guestCategory = determineGuestCategory(guest.getAge());
                    PriceRule guestPriceRule = findPriceRuleForCategory(priceRules, guestCategory);
                    BigDecimal guestPrice = guestPriceRule != null ? guestPriceRule.getBasePrice() : BigDecimal.ZERO;

                    return new PriceCalculationDTO.GuestPriceDTO(
                        null, // No ID yet for new guests
                        guest.getName(),
                        guestPrice,
                        guestCategory
                    );
                })
                .collect(Collectors.toList());

        // Calculate total
        BigDecimal guestTotal = guestPrices.stream()
                .map(PriceCalculationDTO.GuestPriceDTO::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPrice = memberPrice.add(guestTotal);

        return new PriceCalculationDTO(
            event.getEventId(),
            event.getEventName(),
            memberPrice,
            memberType,
            guestPrices,
            totalPrice,
            "INR"
        );
    }

    /**
     * Find price rule for a specific category
     */
    private PriceRule findPriceRuleForCategory(List<PriceRule> priceRules, String category) {
        return priceRules.stream()
                .filter(rule -> rule.getCategory().name().equalsIgnoreCase(category))
                .findFirst()
                .orElse(null);
    }

    /**
     * Determine guest category based on guest entity
     */
    private String determineGuestCategory(Guest guest) {
        // Children under 12 get CHILD rate, others get GUEST rate
        if (guest.getAge() != null && guest.getAge() < 12) {
            return "CHILD";
        }
        return "GUEST";
    }

    /**
     * Determine guest category based on age
     */
    private String determineGuestCategory(Integer age) {
        // Children under 12 get CHILD rate, others get GUEST rate
        if (age != null && age < 12) {
            return "CHILD";
        }
        return "GUEST";
    }

    /**
     * Register a member and add associated guests in one atomic operation.
     */
    @Transactional
    public MemberWithGuestsDTO registerMemberWithGuests(MemberRegistrationWithGuestsDTO dto) {
        // Validate user exists
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate event exists
        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Check for duplicate registration
        memberRepository.findByUserUserIdAndEventEventId(dto.getUserId(), dto.getEventId())
                .ifPresent(m -> { throw new RuntimeException("User already registered for this event"); });

        // Create member
        Member member = new Member();
        member.setUser(user);
        member.setEvent(event);
        member.setMemberType(Member.MemberType.valueOf(dto.getMemberType() != null ? dto.getMemberType() : "PRIMARY"));
        member.setPaymentStatus(Member.PaymentStatus.PENDING);
        member.setCheckedIn(false);

        Member savedMember = memberRepository.save(member);

        // Generate QR for member
        String memberQr = generateQrCodeForMember(savedMember.getMemberId());
        // savedMember was already updated in the DB by generateQrCodeForMember; update local instance if needed
        savedMember.setQrCode(memberQr);
        memberRepository.save(savedMember);

        // Use a final reference so it can be used inside lambdas
        final Member finalMember = savedMember;

        // Create guests if provided
        List<GuestDTO> savedGuests = List.of();
        if (dto.getGuests() != null && !dto.getGuests().isEmpty()) {
            savedGuests = dto.getGuests().stream().map(gdto -> {
                Guest guest = new Guest();
                guest.setMember(finalMember);
                guest.setName(gdto.getName());
                guest.setRelationship(gdto.getRelationship());
                guest.setAge(gdto.getAge());
                guest.setAllowedMeals(gdto.getAllowedMeals() != null ? gdto.getAllowedMeals() : 1);
                guest.setConsumedMeals(0);
                guest.setCheckedIn(false);

                Guest saved = guestRepository.save(guest);
                // Generate QR for guest
                generateQrCodeForGuest(saved);
                return convertGuestToDTO(saved);
            }).collect(Collectors.toList());
        }

        return new MemberWithGuestsDTO(convertToDTO(savedMember), savedGuests);
    }
}
