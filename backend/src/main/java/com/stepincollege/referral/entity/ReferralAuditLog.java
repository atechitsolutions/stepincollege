package com.stepincollege.referral.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "referral_audit_log",
    indexes =
        @Index(
            name = "ix_referral_audit_entity_time",
            columnList = "entity_type,entity_id,created_at"))
public class ReferralAuditLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "entity_type", nullable = false, length = 32)
  private String entityType;

  @Column(name = "entity_id", nullable = false)
  private Long entityId;

  @Column(nullable = false, length = 64)
  private String action;

  @Column(nullable = false, length = 180)
  private String actor;

  @Column(columnDefinition = "TEXT")
  private String details;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  @PrePersist
  void created() {
    createdAt = LocalDateTime.now();
  }
  public void setEntityType(String v){entityType=v;} public void setEntityId(Long v){entityId=v;} public void setAction(String v){action=v;} public void setActor(String v){actor=v;} public void setDetails(String v){details=v;}
  public Long getId(){return id;} public String getEntityType(){return entityType;} public Long getEntityId(){return entityId;} public String getAction(){return action;} public String getActor(){return actor;} public String getDetails(){return details;} public LocalDateTime getCreatedAt(){return createdAt;}
}

