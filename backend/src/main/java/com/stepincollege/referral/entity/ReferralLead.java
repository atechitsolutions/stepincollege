package com.stepincollege.referral.entity;

import com.stepincollege.college.College;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "referral_lead",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_referral_lead_attribution_key",
            columnNames = "attribution_key"),
    indexes = {
      @Index(name = "ix_referral_lead_partner_date", columnList = "partner_id,created_at"),
      @Index(name = "ix_referral_lead_email", columnList = "student_email")
    })
public class ReferralLead {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "partner_id", nullable = false)
  private AdmissionPartner partner;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "college_id")
  private College college;

  @Column(name = "student_name", nullable = false, length = 120)
  private String studentName;

  @Column(name = "student_email", nullable = false, length = 180)
  private String studentEmail;

  @Column(name = "student_phone", length = 40)
  private String studentPhone;

  @Column(length = 180)
  private String institutionInterest;

  @Column(length = 160)
  private String courseInterest;

  @Column(name = "consent_given", nullable = false)
  private boolean consentGiven;

  @Column(name = "consent_at", nullable = false)
  private LocalDateTime consentAt;

  @Column(name = "attribution_key", nullable = false, length = 36)
  private String attributionKey;

  @Column(nullable = false, length = 24)
  private String status = "REFERRED";

  @Column(name = "admission_confirmed_at")
  private LocalDateTime admissionConfirmedAt;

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
  public Long getId(){return id;} public AdmissionPartner getPartner(){return partner;} public void setPartner(AdmissionPartner v){partner=v;}
  public College getCollege(){return college;} public void setCollege(College v){college=v;} public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
  public String getStudentEmail(){return studentEmail;} public void setStudentEmail(String v){studentEmail=v;} public String getStudentPhone(){return studentPhone;} public void setStudentPhone(String v){studentPhone=v;}
  public String getInstitutionInterest(){return institutionInterest;} public void setInstitutionInterest(String v){institutionInterest=v;} public String getCourseInterest(){return courseInterest;} public void setCourseInterest(String v){courseInterest=v;}
  public boolean isConsentGiven(){return consentGiven;} public void setConsentGiven(boolean v){consentGiven=v;} public void setConsentAt(LocalDateTime v){consentAt=v;}
  public String getAttributionKey(){return attributionKey;} public void setAttributionKey(String v){attributionKey=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
  public void setAdmissionConfirmedAt(LocalDateTime v){admissionConfirmedAt=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}

