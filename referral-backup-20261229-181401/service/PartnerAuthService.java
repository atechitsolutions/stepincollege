package com.stepincollege.referral.service;

import com.stepincollege.referral.dto.PartnerLoginRequest;
import com.stepincollege.referral.dto.PartnerSession;
import com.stepincollege.referral.entity.AdmissionPartner;
import com.stepincollege.referral.repository.AdmissionPartnerRepository;
import com.ALL_in_one.service.JwtService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PartnerAuthService {
  private final AdmissionPartnerRepository partners;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  @Transactional(readOnly = true)
  public PartnerSession login(PartnerLoginRequest request) {
    AdmissionPartner partner =
        partners
            .findByEmailIgnoreCase(request.email().trim().toLowerCase(Locale.ROOT))
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect email or password."));

    if ("PENDING".equals(partner.getStatus()))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Your partner application is pending review. Sign in after approval.");
    if ("REJECTED".equals(partner.getStatus()))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Your partner application was rejected. Please contact support.");
    if (!"APPROVED".equals(partner.getStatus()))
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Partner access is not active.");

    var user = partner.getUser();
    if (user == null
        || user.getPassword() == null
        || !("DIRECT_PARTNER".equals(user.getRole()) || "SUBPARTNER".equals(user.getRole()))
        || !passwordEncoder.matches(request.password(), user.getPassword()))
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect email or password.");

    return new PartnerSession(
        jwtService.generateToken(user.getEmail()),
        partner.getFullName(),
        partner.getEmail(),
        user.getRole());
  }
}

