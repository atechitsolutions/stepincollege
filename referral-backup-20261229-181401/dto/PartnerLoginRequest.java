package com.stepincollege.referral.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PartnerLoginRequest(
    @NotBlank @Email @Size(max = 180) String email,
    @NotBlank @Pattern(regexp = "[0-9]{7,15}", message = "Enter your registered phone number without the country code")
        String password) {}

