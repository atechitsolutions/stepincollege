package com.stepincollege.referral.controller;

import com.stepincollege.referral.dto.*;
import com.stepincollege.referral.service.AdmissionReferralService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class AdmissionReferralController {
  private final AdmissionReferralService service;
  private final com.stepincollege.auth.AuthService auth;
  public AdmissionReferralController(AdmissionReferralService service, com.stepincollege.auth.AuthService auth) { this.service=service; this.auth=auth; }

  @PostMapping({"/api/admission-partners/register", "/api/partners/register"})
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String, Object> register(@Valid @RequestBody PartnerInterestRequest request) {
    return service.register(request);
  }

  @GetMapping("/api/admission-partners/referrals/validate")
  public Map<String, Object> validate(@RequestParam String code) {
    return service.validateCode(code);
  }

  @PostMapping("/api/admission-partners/referrals")
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String, Object> referral(
      @RequestParam String code, @Valid @RequestBody ReferralLeadRequest request) {
    return service.submitLead(code, request);
  }

  @PostMapping("/api/referrals")
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String, Object> authenticatedReferral(
      @Valid @RequestBody PartnerReferralRequest request, jakarta.servlet.http.HttpServletRequest requestContext) {
    Long userId=auth.requireUserId(requestContext); if(!auth.hasRole(userId,"DIRECT_PARTNER")&&!auth.hasRole(userId,"SUBPARTNER")) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,"partner_role_required");
    return service.submitAuthenticatedLead(auth.currentEmail(userId), request);
  }

  @GetMapping("/api/admission-partners/me")
  public Map<String, Object> dashboard(jakarta.servlet.http.HttpServletRequest request) {
    Long userId=auth.requireUserId(request); if(!auth.hasRole(userId,"DIRECT_PARTNER")&&!auth.hasRole(userId,"SUBPARTNER")) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,"partner_role_required"); return service.dashboard(auth.currentEmail(userId));
  }

  @PostMapping("/api/admission-partners/me/subpartners")
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String, Object> invite(
      @RequestBody @Valid PartnerInterestRequest request, jakarta.servlet.http.HttpServletRequest context) {
    Long uid=auth.requireRole(context,"DIRECT_PARTNER"); String email=auth.currentEmail(uid); var dashboard=service.dashboard(email);
    return service.invite(((Number)dashboard.get("id")).longValue(), email, request);
  }

  @GetMapping("/api/admin/admission-partners")
  public List<Map<String, Object>> partners(jakarta.servlet.http.HttpServletRequest context) { admin(context);
    return service.adminList();
  }

  @GetMapping("/api/admin/admission-partners/leads")
  public List<Map<String, Object>> leads(jakarta.servlet.http.HttpServletRequest context) { admin(context);
    return service.adminLeads();
  }

  @GetMapping("/api/admin/admission-partners/audit")
  public List<Map<String, Object>> audit(jakarta.servlet.http.HttpServletRequest context) { admin(context);
    return service.adminAudit();
  }

  @PatchMapping("/api/admin/admission-partners/{id}")
  public Map<String, Object> decide(
      @PathVariable Long id,
      @Valid @RequestBody PartnerDecisionRequest request,
      jakarta.servlet.http.HttpServletRequest context) {
    return service.decide(id, request, administrator(context));
  }

  @PatchMapping("/api/admin/admission-partners/{id}/commission-terms")
  public Map<String, Object> commissionTerms(
      @PathVariable Long id,
      @RequestBody @Valid PartnerCommissionTermsRequest request,
      jakarta.servlet.http.HttpServletRequest context) {
    return service.setPartnerCommissionTerms(id, request, administrator(context));
  }

  @PatchMapping("/api/admin/admission-partners/leads/{id}/admission")
  public Map<String, Object> admission(
      @PathVariable Long id,
      @Valid @RequestBody AdmissionStatusRequest request,
      jakarta.servlet.http.HttpServletRequest context) {
    return service.admission(id, request, administrator(context));
  }

  @PostMapping("/api/admin/admission-partners/commissions")
  @ResponseStatus(HttpStatus.CREATED)
  public Map<String, Object> commission(
      @Valid @RequestBody CommissionRequest request, jakarta.servlet.http.HttpServletRequest context) {
    return service.postCommission(request, administrator(context));
  }

  @GetMapping("/api/admin/admission-partners/commissions")
  public List<Map<String, Object>> ledger(jakarta.servlet.http.HttpServletRequest context) { admin(context);
    return service.adminLedger();
  }

  @PatchMapping("/api/admin/admission-partners/commissions/{id}")
  public Map<String, Object> reconcile(
      @PathVariable Long id, @RequestBody Map<String, String> body, jakarta.servlet.http.HttpServletRequest context) {
    return service.reconcile(
        id, body.getOrDefault("status", ""), body.get("remittanceReference"), administrator(context));
  }
  private void admin(jakarta.servlet.http.HttpServletRequest request){auth.requireRole(request,"ADMIN");}
  private String administrator(jakarta.servlet.http.HttpServletRequest request){Long id=auth.requireRole(request,"ADMIN"); return auth.currentEmail(id);}
}

