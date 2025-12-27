package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.QrCode;
import com.devdroid.rti_backend_server.entity.QrCode.ReferenceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QrCodeRepository extends JpaRepository<QrCode, Long> {
    Optional<QrCode> findByQrValue(String qrValue);
    Optional<QrCode> findByReferenceIdAndReferenceType(Long referenceId, ReferenceType referenceType);
    boolean existsByQrValue(String qrValue);
}

