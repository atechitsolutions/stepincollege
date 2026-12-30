package com.stepincollege.referral.repository;

import com.stepincollege.referral.entity.ReferralLead;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferralLeadRepository extends JpaRepository<ReferralLead, Long> {
  List<ReferralLead> findByPartner_IdOrderByCreatedAtDesc(Long partnerId);

  List<ReferralLead> findByPartner_IdInOrderByCreatedAtDesc(List<Long> partnerIds);

  List<ReferralLead> findAllByOrderByCreatedAtDesc();

  boolean existsByStudentEmailIgnoreCaseAndPartner_Id(String email, Long partnerId);
}

