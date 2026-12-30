package com.stepincollege.referral.entity;

import com.stepincollege.auth.UserAccount;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "admission_partner",
    uniqueConstraints = {
      @UniqueConstraint(name = "uk_admission_partner_email", columnNames = "email"),
      @UniqueConstraint(name = "uk_admission_partner_user", columnNames = "user_id"),
      @UniqueConstraint(name = "uk_admission_partner_code", columnNames = "referral_code")
    },
    indexes = @Index(name = "ix_admission_partner_parent_status", columnList = "parent_id,status"))
public class AdmissionPartner {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 120)
  private String fullName;

  @Column(nullable = false, length = 180)
  private String email;

  @Column(length = 40)
  private String phone;

  @Column(nullable = false, length = 80)
  private String experience;

  @Column(name = "college_name", length = 180)
  private String collegeName;

  @ElementCollection
  @CollectionTable(
      name = "admission_partner_colleges",
      joinColumns = @JoinColumn(name = "partner_id"))
  @OrderColumn(name = "college_order")
  @Column(name = "college_name", nullable = false, length = 300)
  private List<String> collegeNames = new ArrayList<>();

  @Column(name = "consulting_amount", precision = 14, scale = 2)
  private java.math.BigDecimal consultingAmount;

  @Column(name = "partner_share_percent", precision = 5, scale = 2)
  private java.math.BigDecimal partnerSharePercent;

  @Column(name = "direct_partner_share_percent", precision = 5, scale = 2)
  private java.math.BigDecimal directPartnerSharePercent;

  @Column(nullable = false, length = 24)
  private String status = "PENDING";

  @Column(name = "referral_code", length = 32)
  private String referralCode;

  @Column(name = "subpartners_allowed", nullable = false)
  private boolean subpartnersAllowed;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", unique = true)
  private UserAccount user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_id")
  private AdmissionPartner parent;

  @Column(nullable = false)
  private LocalDateTime consentAt;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  @Column(nullable = false)
  private LocalDateTime updatedAt;

  @PrePersist
  void created() {
    createdAt = updatedAt = LocalDateTime.now();
  }

  @PreUpdate
  void updated() {
    updatedAt = LocalDateTime.now();
  }

  public Long getId(){return id;} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
  public String getExperience(){return experience;} public void setExperience(String v){experience=v;} public String getCollegeName(){return collegeName;} public void setCollegeName(String v){collegeName=v;}
  public List<String> getCollegeNames(){return collegeNames;} public void setCollegeNames(List<String> v){collegeNames=v;}
  public java.math.BigDecimal getConsultingAmount(){return consultingAmount;} public void setConsultingAmount(java.math.BigDecimal v){consultingAmount=v;}
  public java.math.BigDecimal getPartnerSharePercent(){return partnerSharePercent;} public void setPartnerSharePercent(java.math.BigDecimal v){partnerSharePercent=v;}
  public java.math.BigDecimal getDirectPartnerSharePercent(){return directPartnerSharePercent;} public void setDirectPartnerSharePercent(java.math.BigDecimal v){directPartnerSharePercent=v;}
  public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getReferralCode(){return referralCode;} public void setReferralCode(String v){referralCode=v;}
  public boolean isSubpartnersAllowed(){return subpartnersAllowed;} public void setSubpartnersAllowed(boolean v){subpartnersAllowed=v;}
  public UserAccount getUser(){return user;} public void setUser(UserAccount v){user=v;} public AdmissionPartner getParent(){return parent;} public void setParent(AdmissionPartner v){parent=v;}
  public void setConsentAt(LocalDateTime v){consentAt=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}

