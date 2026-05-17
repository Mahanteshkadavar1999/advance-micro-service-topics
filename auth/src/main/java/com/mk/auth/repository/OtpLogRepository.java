package com.mk.auth.repository;

import com.mk.auth.entity.OtpLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpLogRepository extends JpaRepository<OtpLog, Long> {

    Optional<OtpLog> findTopByMobileNumberAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
            String mobileNumber, LocalDateTime now);

    @Modifying
    @Transactional
    @Query("UPDATE OtpLog o SET o.used = true WHERE o.mobileNumber = :mobile AND o.used = false")
    void invalidateAllOtpsForMobile(String mobile);

    long countByMobileNumberAndCreatedAtAfter(String mobileNumber, LocalDateTime after);
}
