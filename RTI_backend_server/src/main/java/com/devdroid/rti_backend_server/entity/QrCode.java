package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "qr_code", indexes = {
    @Index(name = "idx_qrcode_reference_id_type", columnList = "reference_id,reference_type"),
    @Index(name = "idx_qrcode_is_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "qr_id")
    private Long qrId;

    @Column(name = "reference_id", nullable = false)
    private Long referenceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", nullable = false, columnDefinition = "ENUM('MEMBER','GUEST')")
    private ReferenceType referenceType;

    @Column(name = "qr_value", nullable = false)
    private String qrValue;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum ReferenceType {
        MEMBER, GUEST
    }
}

