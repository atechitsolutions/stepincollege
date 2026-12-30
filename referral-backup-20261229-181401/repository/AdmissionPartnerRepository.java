package com.stepincollege.referral.repository;

import com.stepincollege.referral.entity.AdmissionPartner;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionPartnerRepository extends JpaRepository<AdmissionPartner, Long> {
  Optional<AdmissionPartner> findByEmailIgnoreCase(String email);

  Optional<AdmissionPartner> findByReferralCodeAndStatus(String referralCode, String status);

  Optional<AdmissionPartner> findByUser_EmailIgnoreCase(String email);

  boolean existsByEmailIgnoreCase(String email);

  Optional<AdmissionPartner> findByParent_IdAndCollegeNameIgnoreCase(
      Long parentId, String collegeName);

  boolean existsByReferralCode(String referralCode);

  List<AdmissionPartner> findByParent_IdOrderByCreatedAtDesc(Long parentId);

  List<AdmissionPartner> findAllByOrderByCreatedAtDesc();
}

