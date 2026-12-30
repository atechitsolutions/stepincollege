package com.stepincollege.referral.repository;

import com.stepincollege.referral.entity.ReferralAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferralAuditLogRepository extends JpaRepository<ReferralAuditLog, Long> {
  java.util.List<ReferralAuditLog> findAllByOrderByCreatedAtDesc();
}

