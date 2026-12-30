package com.stepincollege.referral.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PartnerReferralRequest(
    @NotBlank @Size(max = 120) String studentName,
    @NotBlank @Email @Size(max = 180) String studentEmail,
    @NotBlank
        @Pattern(
            regexp = "[0-9]{10}",
            message = "Phone number must contain exactly 10 digits")
        String studentPhone,
    @NotBlank @Size(max = 160) String course,
    @NotNull @Positive Long collegeId,
    @AssertTrue boolean consent) {}

