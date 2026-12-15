package com.stepincollege.faculty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "faculty_profiles")
public class FacultyProfile {
    @Id @Column(name = "user_id") private Long userId;
    @Column(length = 20) private String phone;
    @Column(name = "institution_name", length = 240) private String institutionName;
    @Column(length = 160) private String department;
    @Column(length = 120) private String designation;
    @Column(length = 180) private String qualification;
    @Column(name = "qualification_university", length = 240) private String qualificationUniversity;
    @Column(name = "experience_years", precision = 4, scale = 1) private BigDecimal experienceYears;
    @Column(columnDefinition = "TEXT") private String biography;
    @Column(name = "subject_specialization", length = 180) private String subjectSpecialization;
    @Column(length = 500) private String languages;
    @Column(length = 100) private String city;
    @Column(length = 100) private String state;
    @Column(name = "profile_photo_url", length = 1000) private String profilePhotoUrl;
    @Column(name = "consultation_rate_paise", nullable = false) private long consultationRatePaise;
    @Column(name = "availability_status", nullable = false, length = 16) private String availabilityStatus = "OFFLINE";
    @Column(name = "verification_status", nullable = false, columnDefinition = "ENUM('PENDING','UNDER_REVIEW','APPROVED','REJECTED','SUSPENDED')") private String verificationStatus = "PENDING";
    @Column(name = "verification_notes", length = 1000) private String verificationNotes;
    @Column(name = "created_at", insertable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false) private Instant updatedAt;

    protected FacultyProfile() {}
    public FacultyProfile(Long userId) { this.userId = userId; }
    public Long getUserId() { return userId; }
    public String getPhone() { return phone; }
    public String getInstitutionName() { return institutionName; }
    public String getDepartment() { return department; }
    public String getDesignation() { return designation; }
    public String getQualification() { return qualification; }
    public String getQualificationUniversity() { return qualificationUniversity; }
    public Double getExperienceYears() { return experienceYears == null ? null : experienceYears.doubleValue(); }
    public String getBiography() { return biography; }
    public String getSubjectSpecialization() { return subjectSpecialization; }
    public String getLanguages() { return languages; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getProfilePhotoUrl() { return profilePhotoUrl; }
    public long getConsultationRatePaise() { return consultationRatePaise; }
    public String getAvailabilityStatus() { return availabilityStatus; }
    public String getVerificationStatus() { return verificationStatus; }
    public String getVerificationNotes() { return verificationNotes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(FacultyProfileController.ProfileDraft d) {
        phone=d.phone().trim(); institutionName=d.institutionName().trim(); department=d.department().trim(); designation=d.designation().trim();
        qualification=d.qualification().trim(); qualificationUniversity=blank(d.qualificationUniversity());
        experienceYears=BigDecimal.valueOf(d.experienceYears()); biography=d.biography().trim(); subjectSpecialization=d.subjectSpecialization().trim();
        languages=blank(d.languages()); city=blank(d.city()); state=blank(d.state()); profilePhotoUrl=blank(d.profilePhotoUrl());
        if ("REJECTED".equals(verificationStatus)) verificationStatus="PENDING";
    }
    public void setRate(long paise) { consultationRatePaise=paise; }
    public void setAvailability(String status) { availabilityStatus=status; }
    public void verify(String status, String notes) { verificationStatus=status; verificationNotes=notes; }
    private static String blank(String s) { return s==null||s.isBlank()?null:s.trim(); }
}
