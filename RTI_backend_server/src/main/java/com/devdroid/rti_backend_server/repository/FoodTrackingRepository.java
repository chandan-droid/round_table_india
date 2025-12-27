package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.FoodTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodTrackingRepository extends JpaRepository<FoodTracking, Long> {
    List<FoodTracking> findByEventEventId(Long eventId);
    List<FoodTracking> findByMemberMemberId(Long memberId);
    List<FoodTracking> findByGuestGuestId(Long guestId);
    Optional<FoodTracking> findByMemberMemberIdAndItemTypeItemTypeId(Long memberId, Long itemTypeId);
    Optional<FoodTracking> findByGuestGuestIdAndItemTypeItemTypeId(Long guestId, Long itemTypeId);

    @Query("SELECT SUM(ft.consumedCount) FROM FoodTracking ft WHERE ft.event.eventId = :eventId AND ft.itemType.itemTypeId = :itemTypeId")
    Integer getTotalConsumedByEventAndItemType(@Param("eventId") Long eventId, @Param("itemTypeId") Long itemTypeId);

    Long countByEvent_EventId(Long eventId);
    Long countByEvent_EventIdAndMemberIsNotNull(Long eventId);
    Long countByEvent_EventIdAndGuestIsNotNull(Long eventId);
}
