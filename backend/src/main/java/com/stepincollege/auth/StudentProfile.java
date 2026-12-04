package com.stepincollege.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "preferred_fields", length = 500)
    private String preferredFields;

    protected StudentProfile() {}

    public StudentProfile(Long userId, String preferredFields) {
        this.userId = userId;
        this.preferredFields = preferredFields;
    }

    public String getPreferredFields() { return preferredFields; }
}
