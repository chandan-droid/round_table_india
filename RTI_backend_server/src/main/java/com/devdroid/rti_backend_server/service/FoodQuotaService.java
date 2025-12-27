package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.EventFoodQuotaDTO;
import com.devdroid.rti_backend_server.entity.Event;
import com.devdroid.rti_backend_server.entity.EventFoodQuota;
import com.devdroid.rti_backend_server.entity.FoodItemType;
import com.devdroid.rti_backend_server.repository.EventFoodQuotaRepository;
import com.devdroid.rti_backend_server.repository.EventRepository;
import com.devdroid.rti_backend_server.repository.FoodItemTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FoodQuotaService {

    private final EventFoodQuotaRepository foodQuotaRepository;
    private final EventRepository eventRepository;
    private final FoodItemTypeRepository foodItemTypeRepository;

    public EventFoodQuota createFoodQuota(Long eventId, EventFoodQuotaDTO dto) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        EventFoodQuota quota = new EventFoodQuota();
        quota.setEvent(event);

        // Set food item type if provided
        if (dto.getItemTypeId() != null) {
            FoodItemType itemType = foodItemTypeRepository.findById(dto.getItemTypeId())
                    .orElseThrow(() -> new RuntimeException("Food item type not found"));
            quota.setItemType(itemType);
        }

        quota.setAllowedCount(dto.getAllowedCount() != null ? dto.getAllowedCount() : 1);

        // Set category if provided
        if (dto.getCategory() != null) {
            quota.setCategory(EventFoodQuota.QuotaCategory.valueOf(dto.getCategory().toUpperCase()));
        }

        quota.setDescription(dto.getDescription());

        return foodQuotaRepository.save(quota);
    }

    public EventFoodQuota updateFoodQuota(Long quotaId, EventFoodQuotaDTO dto) {
        EventFoodQuota quota = foodQuotaRepository.findById(quotaId)
                .orElseThrow(() -> new RuntimeException("Food quota not found"));

        // Update food item type if provided
        if (dto.getItemTypeId() != null) {
            FoodItemType itemType = foodItemTypeRepository.findById(dto.getItemTypeId())
                    .orElseThrow(() -> new RuntimeException("Food item type not found"));
            quota.setItemType(itemType);
        }

        if (dto.getAllowedCount() != null) {
            quota.setAllowedCount(dto.getAllowedCount());
        }

        // Update category if provided
        if (dto.getCategory() != null) {
            quota.setCategory(EventFoodQuota.QuotaCategory.valueOf(dto.getCategory().toUpperCase()));
        }

        if (dto.getDescription() != null) {
            quota.setDescription(dto.getDescription());
        }

        return foodQuotaRepository.save(quota);
    }

    public List<EventFoodQuota> getFoodQuotasByEvent(Long eventId) {
        return foodQuotaRepository.findByEvent_EventId(eventId);
    }
}
