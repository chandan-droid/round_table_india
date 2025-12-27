package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.DeviceLog;
import com.devdroid.rti_backend_server.entity.DeviceLog.ActionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeviceLogRepository extends JpaRepository<DeviceLog, Long> {
    List<DeviceLog> findByEventEventId(Long eventId);
    List<DeviceLog> findByEvent_EventId(Long eventId);
    List<DeviceLog> findByEvent_EventIdAndActionType(Long eventId, DeviceLog.ActionType actionType);
    List<DeviceLog> findByEvent_EventIdAndStaff_UserId(Long eventId, Long userId);
    List<DeviceLog> findByEvent_EventIdAndActionTypeAndStaff_UserId(Long eventId, DeviceLog.ActionType actionType, Long userId);
    List<DeviceLog> findByDeviceId(String deviceId);
    List<DeviceLog> findByStaffUserId(Long staffId);
    List<DeviceLog> findByActionType(ActionType actionType);
    List<DeviceLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    List<DeviceLog> findByEventEventIdAndActionType(Long eventId, ActionType actionType);
}
