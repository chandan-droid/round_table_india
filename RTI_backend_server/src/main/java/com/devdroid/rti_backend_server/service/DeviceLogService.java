package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.DeviceLogDTO;
import com.devdroid.rti_backend_server.entity.DeviceLog;
import com.devdroid.rti_backend_server.repository.DeviceLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeviceLogService {

    private final DeviceLogRepository deviceLogRepository;

    public List<DeviceLogDTO> getEventStaffLogs(Long eventId, String actionType, Long staffUserId) {
        List<DeviceLog> logs;

        if (actionType != null && staffUserId != null) {
            DeviceLog.ActionType action = DeviceLog.ActionType.valueOf(actionType.toUpperCase());
            logs = deviceLogRepository.findByEvent_EventIdAndActionTypeAndStaff_UserId(eventId, action, staffUserId);
        } else if (actionType != null) {
            DeviceLog.ActionType action = DeviceLog.ActionType.valueOf(actionType.toUpperCase());
            logs = deviceLogRepository.findByEvent_EventIdAndActionType(eventId, action);
        } else if (staffUserId != null) {
            logs = deviceLogRepository.findByEvent_EventIdAndStaff_UserId(eventId, staffUserId);
        } else {
            logs = deviceLogRepository.findByEvent_EventId(eventId);
        }

        return logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private DeviceLogDTO convertToDTO(DeviceLog log) {
        DeviceLogDTO dto = new DeviceLogDTO();
        dto.setLogId(log.getLogId());
        dto.setDeviceId(log.getDeviceId());
        dto.setDeviceName(log.getDeviceName());
        dto.setEventId(log.getEvent().getEventId());
        dto.setEventName(log.getEvent().getEventName());
        dto.setActionType(log.getActionType().name());
        dto.setDescription(log.getDescription());
        dto.setSuccessStatus(log.getSuccessStatus());
        dto.setTimestamp(log.getTimestamp());

        if (log.getStaff() != null) {
            dto.setStaffId(log.getStaff().getUserId());
            dto.setStaffUsername(log.getStaff().getUsername());
        }
        
        return dto;
    }
}
