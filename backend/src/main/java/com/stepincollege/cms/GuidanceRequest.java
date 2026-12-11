package com.stepincollege.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "guidance_requests")
public class GuidanceRequest {
    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(nullable = false, length = 180)
    private String interest;

    @Column(length = 180)
    private String pathway;

    @Column(nullable = false, length = 32)
    private String status = "NEW";

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected GuidanceRequest() {}

    public GuidanceRequest(String name, String email, String phone, String interest, String pathway) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.interest = interest;
        this.pathway = pathway;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getInterest() { return interest; }
    public String getPathway() { return pathway; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void update(String name, String email, String phone, String interest, String pathway, String status) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.interest = interest;
        this.pathway = pathway;
        if (status != null && !status.isBlank()) this.status = status;
    }
}
