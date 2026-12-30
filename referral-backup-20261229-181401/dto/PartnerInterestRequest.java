package com.stepincollege.referral.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record PartnerInterestRequest(
    @NotBlank @Size(max = 120) String fullName,
    @NotBlank @Email @Size(max = 180) String email,
    @NotBlank @Pattern(regexp = "[0-9]{10}", message = "Phone number must contain exactly 10 digits")
        String phone,
    @NotBlank @Size(max = 80) String experience,
    @Size(max = 180) String collegeName,
    @Size(max = 120) List<@NotBlank @Size(max = 300) String> collegeNames,
    @Size(max = 32) String parentReferralCode,
    @AssertTrue boolean consent) {}

