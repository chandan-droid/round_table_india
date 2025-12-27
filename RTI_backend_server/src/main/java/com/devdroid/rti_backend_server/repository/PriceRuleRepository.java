package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.PriceRule;
import com.devdroid.rti_backend_server.entity.PriceRule.PriceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceRuleRepository extends JpaRepository<PriceRule, Long> {
    List<PriceRule> findByEventEventId(Long eventId);

    List<PriceRule> findByEvent_EventId(Long eventId);

    List<PriceRule> findByEventEventIdAndIsActive(Long eventId, Boolean isActive);

    List<PriceRule> findByEvent_EventIdAndIsActive(Long eventId, Boolean isActive);

    @Query("SELECT pr FROM PriceRule pr WHERE pr.event.eventId = :eventId AND pr.category = :category " +
           "AND pr.isActive = true AND (pr.startDate IS NULL OR pr.startDate <= :now) " +
           "AND (pr.endDate IS NULL OR pr.endDate >= :now)")
    Optional<PriceRule> findActivePriceRule(@Param("eventId") Long eventId,
                                           @Param("category") PriceCategory category,
                                           @Param("now") LocalDateTime now);
}
