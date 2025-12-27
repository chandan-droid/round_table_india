package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.entity.Event;
import com.devdroid.rti_backend_server.entity.PriceRule;
import com.devdroid.rti_backend_server.repository.EventRepository;
import com.devdroid.rti_backend_server.repository.PriceRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PriceRuleService {

    private final PriceRuleRepository priceRuleRepository;
    private final EventRepository eventRepository;

    public PriceRule createPriceRule(Long eventId, PriceRule priceRule) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        priceRule.setEvent(event);

        return priceRuleRepository.save(priceRule);
    }

    public PriceRule updatePriceRule(Long priceRuleId, PriceRule updatedRule) {
        PriceRule existingRule = priceRuleRepository.findById(priceRuleId)
                .orElseThrow(() -> new RuntimeException("Price rule not found"));

        existingRule.setCategory(updatedRule.getCategory());
        existingRule.setBasePrice(updatedRule.getBasePrice());
        existingRule.setStartDate(updatedRule.getStartDate());
        existingRule.setEndDate(updatedRule.getEndDate());
        existingRule.setIsActive(updatedRule.getIsActive());
        existingRule.setDescription(updatedRule.getDescription());

        return priceRuleRepository.save(existingRule);
    }

    public PriceRule togglePriceRuleStatus(Long priceRuleId, Boolean active) {
        PriceRule priceRule = priceRuleRepository.findById(priceRuleId)
                .orElseThrow(() -> new RuntimeException("Price rule not found"));

        priceRule.setIsActive(active);

        return priceRuleRepository.save(priceRule);
    }

    public List<PriceRule> getPriceRulesByEvent(Long eventId) {
        return priceRuleRepository.findByEvent_EventId(eventId);
    }
}
