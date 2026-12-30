package com.stepincollege.referral.controller;

import com.stepincollege.referral.dto.PartnerLoginRequest;
import com.stepincollege.referral.dto.PartnerSession;
import com.stepincollege.referral.service.PartnerAuthService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PartnerAuthController {
  private static final String COOKIE_NAME = "PARTNER_SESSION";
  private final PartnerAuthService service;

  @Value("${app.jwt.expiration}")
  private long tokenExpirationMillis;

  @Value("${app.security.cookie-secure:false}")
  private boolean secureCookie;

  @PostMapping("/api/partners/login")
  public ResponseEntity<Map<String, Object>> login(
      @Valid @RequestBody PartnerLoginRequest request, HttpServletRequest httpRequest) {
    PartnerSession session = service.login(request);
    ResponseCookie cookie =
        ResponseCookie.from(COOKIE_NAME, session.token())
            .httpOnly(true)
            .secure(secureCookie || isSecureRequest(httpRequest))
            .sameSite("Lax")
            .path("/api")
            .maxAge(Duration.ofMillis(tokenExpirationMillis))
            .build();
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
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
  public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
    ResponseCookie cookie =
        ResponseCookie.from(COOKIE_NAME, "")
            .httpOnly(true)
            .secure(secureCookie || isSecureRequest(httpRequest))
            .sameSite("Lax")
            .path("/api")
            .maxAge(Duration.ZERO)
            .build();
    return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
  }

  private boolean isSecureRequest(HttpServletRequest request) {
    return request.isSecure()
        || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
  }
}

