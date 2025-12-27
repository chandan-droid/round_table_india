package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.EventFoodQuota;
import com.devdroid.rti_backend_server.entity.EventFoodQuota.QuotaCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventFoodQuotaRepository extends JpaRepository<EventFoodQuota, Long> {
    List<EventFoodQuota> findByEventEventId(Long eventId);

    List<EventFoodQuota> findByEvent_EventId(Long eventId);

    List<EventFoodQuota> findByEventEventIdAndCategory(Long eventId, QuotaCategory category);
    Optional<EventFoodQuota> findByEventEventIdAndItemTypeItemTypeIdAndCategory(Long eventId, Long itemTypeId, QuotaCategory category);
}
