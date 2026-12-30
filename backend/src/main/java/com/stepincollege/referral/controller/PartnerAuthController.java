package com.stepincollege.referral.controller;

import com.stepincollege.referral.dto.PartnerLoginRequest;
import com.stepincollege.referral.dto.PartnerSession;
import com.stepincollege.referral.service.PartnerAuthService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
public class PartnerAuthController {
  private static final String COOKIE_NAME = "PARTNER_SESSION";
  private final PartnerAuthService service;
  private final com.stepincollege.auth.AuthService authService;

  public PartnerAuthController(PartnerAuthService service, com.stepincollege.auth.AuthService authService) { this.service=service; this.authService=authService; }

  @Value("${app.security.cookie-secure:false}")
  private boolean secureCookie;

  @PostMapping("/api/partners/login")
  public ResponseEntity<Map<String, Object>> login(
      @Valid @RequestBody PartnerLoginRequest request, HttpServletRequest httpRequest, HttpServletResponse response) {
    PartnerSession session = service.login(request);
    authService.login(request.email(), request.password(), httpRequest, response);
    return ResponseEntity.ok()
        .body(
            Map.of(
                "authenticated",
                true,
                "fullName",
                session.fullName(),
                "email",
                session.email(),
                "role",
                session.role()));
  }

  @PostMapping("/api/partners/logout")
  public ResponseEntity<Void> logout(HttpServletRequest httpRequest, HttpServletResponse response) {
    authService.logout(httpRequest,response); return ResponseEntity.noContent().build();
  }

  @PutMapping("/api/partners/password")
  public ResponseEntity<Void> setPassword(@jakarta.validation.Valid @RequestBody PasswordRequest body,HttpServletRequest request) {
    Long uid=authService.requireUserId(request); if(!authService.hasRole(uid,"DIRECT_PARTNER")&&!authService.hasRole(uid,"SUBPARTNER")) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"partner_role_required"); authService.setPartnerPassword(uid,body.password()); return ResponseEntity.noContent().build();
  }
  public record PasswordRequest(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min=10,max=72) String password) {}

  private boolean isSecureRequest(HttpServletRequest request) {
    return request.isSecure()
        || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
  }
}

