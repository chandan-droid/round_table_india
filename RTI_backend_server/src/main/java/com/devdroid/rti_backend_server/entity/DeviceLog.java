package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_log", indexes = {
    @Index(name = "idx_devicelog_event_id", columnList = "event_id"),
    @Index(name = "idx_devicelog_staff_id", columnList = "staff_id"),
    @Index(name = "idx_devicelog_device_id", columnList = "device_id"),
    @Index(name = "idx_devicelog_action_type", columnList = "action_type"),
    @Index(name = "idx_devicelog_timestamp", columnList = "timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Column(name = "device_name", length = 100)
    private String deviceName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id")
    private User staff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, columnDefinition = "ENUM('LOGIN','LOGOUT','SCAN','SYNC','ERROR')")
    private ActionType actionType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "success_status")
    private Boolean successStatus = true;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    public enum ActionType {
        LOGIN, LOGOUT, SCAN, SYNC, ERROR
    }
}
