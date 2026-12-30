package com.stepincollege.referral.service;

import com.stepincollege.referral.dto.PartnerLoginRequest;
import com.stepincollege.referral.dto.PartnerSession;
import com.stepincollege.referral.entity.AdmissionPartner;
import com.stepincollege.referral.repository.AdmissionPartnerRepository;
import com.stepincollege.auth.AuthService;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PartnerAuthService {
  private final AdmissionPartnerRepository partners;
  private final AuthService authService;

  public PartnerAuthService(AdmissionPartnerRepository partners, AuthService authService) { this.partners=partners; this.authService=authService; }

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

    String accountEmail = authService.loginPartner(request.email(), request.password());
    var user = partner.getUser();
    if (user == null || !user.getEmail().equalsIgnoreCase(accountEmail)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Partner account is not linked.");

    return new PartnerSession(
        "",
        partner.getFullName(),
        partner.getEmail(),
        partner.getParent() == null ? "DIRECT_PARTNER" : "SUBPARTNER");
  }
}

