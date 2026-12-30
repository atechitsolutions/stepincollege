package com.stepincollege.referral.service;

import com.ALL_in_one.collegecatalog.entity.College;
import com.ALL_in_one.collegecatalog.repository.CollegeRepository;
import com.ALL_in_one.entity.User;
import com.stepincollege.referral.dto.*;
import com.stepincollege.referral.entity.*;
import com.stepincollege.referral.repository.*;
import com.stepincollege.referral.repository.ReferralAuditLogRepository;
import com.ALL_in_one.repository.UserRepository;
import com.ALL_in_one.notification.EmailNotificationService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AdmissionReferralService {
    private final AdmissionPartnerRepository partners;
    private final ReferralLeadRepository leads;
    private final ReferralCommissionRepository commissions;
    private final ReferralAuditLogRepository auditLogs;
    private final UserRepository users;
    private final CollegeRepository colleges;
    private final PasswordEncoder passwordEncoder;
    private final EmailNotificationService emailNotifications;

    @Transactional
    public Map<String, Object> register(PartnerInterestRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (partners.existsByEmailIgnoreCase(email))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An enquiry for this email is already recorded. Contact support if you need help.");
        String experience = request.experience().trim();
        boolean subpartnerRequest = "Subpartner".equalsIgnoreCase(experience);
        String parentCode = clean(request.parentReferralCode());
        if (subpartnerRequest && parentCode == null)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter your super partner's referral code.");
        if (!subpartnerRequest && parentCode != null)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Select Subpartner to use a super partner referral code.");
        AdmissionPartner parent = null;
        if (subpartnerRequest) {
            parent =
                    partners
                            .findByReferralCodeAndStatus(parentCode.toUpperCase(Locale.ROOT), "APPROVED")
                            .orElseThrow(() ->
                                    new ResponseStatusException(
                                            HttpStatus.BAD_REQUEST,
                                            "The super partner referral code is invalid or inactive."));
            if (parent.getParent() != null || !parent.isSubpartnersAllowed())
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "This referral code cannot accept subpartner requests.");
        }
        List<String> collegeNames = parent == null
                ? requestedCollegeNames(request)
                : partnerCollegeNames(parent);
        if (parent == null && collegeNames.isEmpty())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter the college or university you work with.");
        AdmissionPartner partner = new AdmissionPartner();
        partner.setFullName(request.fullName().trim());
        partner.setEmail(email);
        partner.setPhone(clean(request.phone()));
        partner.setExperience(subpartnerRequest ? "Subpartner" : experience);
        partner.setCollegeName(
                parent == null
                        ? Optional.ofNullable(clean(request.collegeName())).orElse(
                        collegeNames.isEmpty() ? null : collegeNames.get(0))
                        : parent.getCollegeName());
        partner.setCollegeNames(collegeNames);
        partner.setParent(parent);
        partner.setConsentAt(LocalDateTime.now());
        partners.save(partner);
        emailNotifications.enqueue("Admission partner registration", "Admission partners page", Map.of(
                "Name", partner.getFullName(), "Email", partner.getEmail(), "Phone", Objects.toString(partner.getPhone(), ""),
                "College", String.join(", ", collegeNames), "Request type", subpartnerRequest ? "Subpartner" : "Partner"));
        String action =
                subpartnerRequest ? "SUBPARTNER_REQUEST_SUBMITTED" : "PARTNER_INTEREST_SUBMITTED";
        String details =
                subpartnerRequest
                        ? "Consent recorded; super partner id=" + parent.getId()
                        : "Consent recorded.";
        audit(action, "PARTNER", partner.getId(), email, details);
        String message =
                subpartnerRequest
                        ? "Your subpartner request has been submitted for review. "
                        + "Review may take 24 to 48 hours. If approved, sign in using Partner login "
                        + "with your registered email and your phone number without its country code."
                        : "Your partner interest has been submitted for review. After approval, sign in with your registered email and phone number without its country code.";
        return Map.of("id", partner.getId(), "status", partner.getStatus(), "message", message);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> adminList() {
        return partners.findAllByOrderByCreatedAtDesc().stream().map(this::partnerView).toList();
    }

    @Transactional
    public Map<String, Object> decide(Long id, PartnerDecisionRequest request, String admin) {
        AdmissionPartner partner = partner(id);
        String status = request.status();
        if ("APPROVED".equals(status)) {
            String accountEmail =
                    (request.userEmail() == null || request.userEmail().isBlank())
                            ? partner.getEmail()
                            : request.userEmail().trim().toLowerCase(Locale.ROOT);
            if (!accountEmail.equalsIgnoreCase(partner.getEmail()))
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "The partner account email must match the applicant email.");
            String initialPassword = phoneNumberWithoutCountryCode(partner.getPhone());
            String expectedRole = partner.getParent() == null ? "DIRECT_PARTNER" : "SUBPARTNER";
            Optional<User> existing = users.findByEmail(accountEmail);
            User user;
            if (existing.isPresent()) {
                user = existing.get();
            } else {
                user = new User();
                user.setFullName(partner.getFullName());
                user.setEmail(accountEmail);
                user.setRole(expectedRole);
                user.setCreatedAt(LocalDateTime.now());
            }

            if (!"STUDENT".equals(user.getRole()) && !expectedRole.equals(user.getRole())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "That account has a role that cannot be assigned to this partner relationship.");
            }

            if (partner.getParent() != null
                    && (!"APPROVED".equals(partner.getParent().getStatus())
                    || !partner.getParent().isSubpartnersAllowed())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "The direct partner is not authorised to manage this subpartner relationship.");
            }

            if ("STUDENT".equals(user.getRole())) {
                user.setRole(expectedRole);
            }

            // The users.password column is NOT NULL, so set the encoded password
            // before saving a newly-created user.
            user.setPassword(passwordEncoder.encode(initialPassword));
            user = users.save(user);
            partner.setUser(user);
            partner.setReferralCode(
                    partner.getReferralCode() == null ? newCode() : partner.getReferralCode());
            partner.setSubpartnersAllowed(Boolean.TRUE.equals(request.subpartnersAllowed()));
        }
        partner.setStatus(status);
        partners.save(partner);
        audit(
                "PARTNER_" + status,
                "PARTNER",
                id,
                admin,
                "subpartnersAllowed=" + partner.isSubpartnersAllowed());
        return partnerView(partner);
    }

    @Transactional
    public Map<String, Object> invite(
            Long parentId, String username, PartnerInterestRequest request) {
        AdmissionPartner parent = approvedByEmail(username);
        if (!Objects.equals(parent.getId(), parentId))
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only create an invitation under your own partner account.");
        if (parent.getParent() != null)
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Subpartners cannot create further subpartner levels.");
        if (!parent.isSubpartnersAllowed())
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Your partner agreement does not currently permit subpartners.");
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (partners.existsByEmailIgnoreCase(email))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A partner enquiry for this email already exists.");
        AdmissionPartner sub = new AdmissionPartner();
        sub.setFullName(request.fullName().trim());
        sub.setEmail(email);
        sub.setPhone(clean(request.phone()));
        sub.setExperience(request.experience().trim());
        sub.setCollegeName(
                clean(request.collegeName()) == null
                        ? parent.getCollegeName()
                        : clean(request.collegeName()));
        sub.setCollegeNames(partnerCollegeNames(parent));
        sub.setConsentAt(LocalDateTime.now());
        sub.setParent(parent);
        partners.save(sub);
        emailNotifications.enqueue("Admission subpartner request", "Admission partner dashboard", Map.of(
                "Submission ID", sub.getId(), "Name", sub.getFullName(), "Email", sub.getEmail(),
                "Phone", Objects.toString(sub.getPhone(), ""), "Parent partner", parent.getFullName()));
        audit(
                "SUBPARTNER_INVITED",
                "PARTNER",
                sub.getId(),
                username,
                "Direct partner id=" + parent.getId());
        return Map.of(
                "id",
                sub.getId(),
                "status",
                sub.getStatus(),
                "message",
                "Subpartner invitation recorded. Administrator review is required before access.");
    }

    @Transactional
    public Map<String, Object> setPartnerCommissionTerms(
            Long id, PartnerCommissionTermsRequest request, String admin) {
        AdmissionPartner partner = partner(id);
        if (!"APPROVED".equals(partner.getStatus()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Commission terms can only be set for approved partners.");
        BigDecimal directShare =
                partner.getDirectPartnerSharePercent() == null
                        ? BigDecimal.ZERO
                        : partner.getDirectPartnerSharePercent();
        if (request.partnerSharePercent().add(directShare).compareTo(new BigDecimal("100.00")) > 0)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Combined partner shares cannot exceed 100 percent.");
        partner.setPartnerSharePercent(request.partnerSharePercent());
        partners.save(partner);
        audit(
                "PARTNER_COMMISSION_TERMS_UPDATED",
                "PARTNER",
                id,
                admin,
                "Colleges=" + String.join(", ", partnerCollegeNames(partner))
                        + ", partnerSharePercent=" + request.partnerSharePercent());
        return partnerView(partner);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(String username) {
        AdmissionPartner partner = approvedByEmail(username);
        List<AdmissionPartner> children = partners.findByParent_IdOrderByCreatedAtDesc(partner.getId());
        List<AdmissionPartner> network = new ArrayList<>();
        network.add(partner);
        if (partner.getParent() == null) network.addAll(children);
        List<Long> networkIds = network.stream().map(AdmissionPartner::getId).toList();
        List<ReferralLead> own = leads.findByPartner_IdInOrderByCreatedAtDesc(networkIds);
        List<ReferralLead> personalLeads =
                own.stream().filter(l -> l.getPartner().getId().equals(partner.getId())).toList();
        List<Map<String, Object>> childRows =
                children.stream()
                        .map(child -> {
                            Map<String, Object> row = partnerSummaryView(child);
                            List<ReferralLead> childLeads =
                                    own.stream().filter(l -> l.getPartner().getId().equals(child.getId())).toList();
                            row.put("leadCount", childLeads.size());
                            row.put(
                                    "admissions",
                                    childLeads.stream()
                                            .filter(l -> "ADMISSION_CONFIRMED".equals(l.getStatus()))
                                            .count());
                            return row;
                        })
                        .toList();
        List<ReferralCommission> ledger =
                commissions.findByPartner_IdInOrDirectPartner_IdInOrderByCreatedAtDesc(
                        networkIds, networkIds);
        BigDecimal payable =
                ledger.stream()
                        .filter(c -> "PAYABLE".equals(c.getStatus()))
                        .map(c ->
                                c.getPartner().getId().equals(partner.getId())
                                        ? c.getPartnerAmount()
                                        : c.getDirectPartnerAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<Map<String, Object>> personalLedger =
                ledger.stream()
                        .filter(c ->
                                c.getPartner().getId().equals(partner.getId())
                                        || (c.getDirectPartner() != null
                                        && c.getDirectPartner().getId().equals(partner.getId())))
                        .map(c -> {
                            Map<String, Object> row = new LinkedHashMap<>();
                            boolean directEarning =
                                    c.getDirectPartner() != null
                                            && c.getDirectPartner().getId().equals(partner.getId());
                            row.put("id", c.getId());
                            row.put("leadId", c.getLead().getId());
                            row.put("institutionReference", c.getInstitutionReference());
                            row.put("status", c.getStatus());
                            row.put("createdAt", c.getCreatedAt());
                            row.put(
                                    "myAmount", directEarning ? c.getDirectPartnerAmount() : c.getPartnerAmount());
                            return row;
                        })
                        .toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", partner.getId());
        result.put("name", partner.getFullName());
        result.put("status", partner.getStatus());
        result.put("role", partner.getParent() == null ? "SUPER_PARTNER" : "PARTNER");
        result.put("collegeName", partner.getCollegeName());
        result.put("referralCode", partner.getReferralCode());
        result.put("referralUrl", "/admission-partners?ref=" + partner.getReferralCode());
        result.put("leads", personalLeads.stream().map(this::leadView).toList());
        result.put(
                "networkLeads",
                own.stream()
                        .map(l -> {
                            Map<String, Object> row = leadView(l);
                            row.put("partnerId", l.getPartner().getId());
                            row.put("partnerName", l.getPartner().getFullName());
                            return row;
                        })
                        .toList());
        result.put("subpartners", childRows);
        result.put("ledger", personalLedger);
        result.put("payable", payable);
        result.put(
                "pendingRemittance",
                ledger.stream()
                        .filter(c -> "PENDING_REMITTANCE".equals(c.getStatus()))
                        .map(c -> earningFor(c, partner.getId()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put(
                "totalEarnings",
                ledger.stream()
                        .filter(c -> !"REVERSED".equals(c.getStatus()))
                        .map(c -> earningFor(c, partner.getId()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put("networkLeadCount", own.size());
        result.put(
                "networkAdmissions",
                own.stream().filter(l -> "ADMISSION_CONFIRMED".equals(l.getStatus())).count());
        return result;
    }

    private BigDecimal earningFor(ReferralCommission c, Long partnerId) {
        return c.getDirectPartner() != null && c.getDirectPartner().getId().equals(partnerId)
                ? c.getDirectPartnerAmount()
                : c.getPartnerAmount();
    }

    @Transactional
    public Map<String, Object> submitLead(String code, ReferralLeadRequest request) {
        AdmissionPartner partner =
                partners
                        .findByReferralCodeAndStatus(code, "APPROVED")
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Referral code is invalid or inactive."));
        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        if (leads.existsByStudentEmailIgnoreCaseAndPartner_Id(email, partner.getId()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This student is already attributed to this partner.");
        ReferralLead lead = new ReferralLead();
        lead.setPartner(partner);
        lead.setStudentName(request.studentName().trim());
        lead.setStudentEmail(email);
        lead.setStudentPhone(clean(request.studentPhone()));
        lead.setInstitutionInterest(clean(request.institutionInterest()));
        lead.setCourseInterest(clean(request.courseInterest()));
        lead.setConsentGiven(true);
        lead.setConsentAt(LocalDateTime.now());
        lead.setAttributionKey(UUID.randomUUID().toString());
        leads.save(lead);
        emailNotifications.enqueue("Admission student referral", "Partner referral form", Map.of(
                "Submission ID", lead.getId(), "Student name", lead.getStudentName(),
                "Student email", lead.getStudentEmail(), "Phone", Objects.toString(lead.getStudentPhone(), ""),
                "Institution", Objects.toString(lead.getInstitutionInterest(), ""),
                "Course", Objects.toString(lead.getCourseInterest(), ""), "Partner", partner.getFullName()));
        audit(
                "REFERRAL_SUBMITTED",
                "LEAD",
                lead.getId(),
                partner.getEmail(),
                "Student consent recorded; attribution key created.");
        return Map.of(
                "id",
                lead.getId(),
                "attributionKey",
                lead.getAttributionKey(),
                "status",
                lead.getStatus(),
                "message",
                "Student referral recorded with consent.");
    }

    @Transactional
    public Map<String, Object> submitAuthenticatedLead(
            String username, PartnerReferralRequest request) {
        AdmissionPartner partner = approvedByEmail(username);
        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        if (leads.existsByStudentEmailIgnoreCaseAndPartner_Id(email, partner.getId()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This student is already attributed to this partner.");
        College college =
                colleges
                        .findById(request.collegeId())
                        .orElseThrow(() ->
                                new ResponseStatusException(HttpStatus.NOT_FOUND, "College not found."));
        ReferralLead lead = new ReferralLead();
        lead.setPartner(partner);
        lead.setCollege(college);
        lead.setStudentName(request.studentName().trim());
        lead.setStudentEmail(email);
        lead.setStudentPhone(request.studentPhone().trim());
        lead.setInstitutionInterest(college.getName());
        lead.setCourseInterest(request.course().trim());
        lead.setConsentGiven(true);
        lead.setConsentAt(LocalDateTime.now());
        lead.setAttributionKey(UUID.randomUUID().toString());
        lead.setStatus("SUBMITTED");
        leads.save(lead);
        emailNotifications.enqueue(
                "Admission student referral",
                "Partner dashboard",
                Map.of(
                        "Submission ID",
                        lead.getId(),
                        "Student name",
                        lead.getStudentName(),
                        "Student email",
                        lead.getStudentEmail(),
                        "Phone",
                        lead.getStudentPhone(),
                        "College",
                        college.getName(),
                        "Course",
                        lead.getCourseInterest(),
                        "Partner",
                        partner.getFullName()));
        audit(
                "REFERRAL_SUBMITTED",
                "LEAD",
                lead.getId(),
                partner.getEmail(),
                "Student consent recorded; partner dashboard referral.");
        Map<String, Object> response = leadView(lead);
        response.put("message", "Student referral submitted successfully.");
        return response;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> validateCode(String code) {
        AdmissionPartner partner =
                partners
                        .findByReferralCodeAndStatus(code, "APPROVED")
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Referral code is invalid or inactive."));
        return Map.of("valid", true, "referralCode", code, "partnerName", partner.getFullName());
    }

    @Transactional
    public Map<String, Object> admission(Long leadId, AdmissionStatusRequest request, String admin) {
        ReferralLead lead =
                leads
                        .findById(leadId)
                        .orElseThrow(() ->
                                new ResponseStatusException(HttpStatus.NOT_FOUND, "Referral lead not found."));
        String current = lead.getStatus(), next = request.status();
        boolean allowed =
                Set.of("REFERRED", "SUBMITTED").contains(current)
                        && Set.of("IN_REVIEW", "WITHDRAWN").contains(next)
                        || "IN_REVIEW".equals(current)
                        && Set.of("ADMISSION_CONFIRMED", "WITHDRAWN").contains(next);
        if (!allowed)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "That referral status transition is not allowed.");
        lead.setStatus(request.status());
        if ("ADMISSION_CONFIRMED".equals(request.status()))
            lead.setAdmissionConfirmedAt(LocalDateTime.now());
        leads.save(lead);
        audit("LEAD_" + request.status(), "LEAD", leadId, admin, "Lead status updated.");
        return leadView(lead);
    }

    @Transactional
    public Map<String, Object> postCommission(CommissionRequest request, String admin) {
        var existing = commissions.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) return commissionView(existing.get());
        ReferralLead lead =
                leads
                        .findById(request.leadId())
                        .orElseThrow(() ->
                                new ResponseStatusException(HttpStatus.NOT_FOUND, "Referral lead not found."));
        if (!"ADMISSION_CONFIRMED".equals(lead.getStatus()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Commission can only be recorded for a confirmed admission.");
        if (lead.getPartner().getPartnerSharePercent() == null)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Set this approved partner's commission terms before recording a commission.");
        BigDecimal agreedAmount =
                lead.getCollege() == null ? null : lead.getCollege().getCommissionAmount();
        BigDecimal total =
                (agreedAmount == null ? new BigDecimal("1000.00") : agreedAmount)
                        .setScale(2, RoundingMode.HALF_UP);
        BigDecimal pct = lead.getPartner().getPartnerSharePercent().setScale(2, RoundingMode.HALF_UP);
        BigDecimal directPct =
                (lead.getPartner().getParent() == null
                        ? request.directPartnerSharePercent()
                        : (lead.getPartner().getDirectPartnerSharePercent() == null
                        ? request.directPartnerSharePercent()
                        : lead.getPartner().getDirectPartnerSharePercent()))
                        .setScale(2, RoundingMode.HALF_UP);
        if (pct.add(directPct).compareTo(new BigDecimal("100.00")) > 0)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Combined direct and subpartner shares cannot exceed the institutional commission.");
        AdmissionPartner direct = lead.getPartner().getParent();
        if (directPct.signum() > 0 && (direct == null || !direct.isSubpartnersAllowed()))
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A direct-partner share is only valid for an approved subpartner referral "
                            + "covered by an authorised agreement.");
        CommissionAllocation allocation = CommissionAllocation.calculate(total, pct, directPct);
        BigDecimal partnerShare = allocation.referringPartner(),
                directShare = allocation.directPartner(),
                platformShare = allocation.platform();
        ReferralCommission entry = new ReferralCommission();
        entry.setPartner(lead.getPartner());
        entry.setDirectPartner(directPct.signum() > 0 ? direct : null);
        entry.setLead(lead);
        entry.setInstitutionalAmount(total);
        entry.setPartnerSharePercent(pct);
        entry.setPartnerAmount(partnerShare);
        entry.setDirectPartnerSharePercent(directPct);
        entry.setDirectPartnerAmount(directShare);
        entry.setPlatformAmount(platformShare);
        entry.setIdempotencyKey(request.idempotencyKey().trim());
        entry.setInstitutionReference(clean(request.institutionReference()));
        entry.setCreatedBy(admin);
        entry.setStatus("PENDING_REMITTANCE");
        commissions.save(entry);
        audit(
                "COMMISSION_POSTED",
                "COMMISSION",
                entry.getId(),
                admin,
                "idempotencyKey=" + entry.getIdempotencyKey());
        return commissionView(entry);
    }

    @Transactional
    public Map<String, Object> reconcile(Long id, String status, String reference, String admin) {
        if (!Set.of("PENDING_REMITTANCE", "PAYABLE", "REVERSED").contains(status))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported commission status.");
        ReferralCommission entry =
                commissions
                        .findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(HttpStatus.NOT_FOUND, "Commission entry not found."));
        if ("REVERSED".equals(entry.getStatus()) && !"REVERSED".equals(status))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reversed ledger entries cannot be reopened. Create a correcting entry instead.");
        if ("PAYABLE".equals(status)) {
            if (reference == null || reference.isBlank())
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A verified institutional remittance reference is required before "
                                + "the partner share becomes payable.");
            entry.setRemittanceReference(reference.trim());
            entry.setReconciledAt(LocalDateTime.now());
        }
        entry.setStatus(status);
        commissions.save(entry);
        audit(
                "COMMISSION_" + status,
                "COMMISSION",
                id,
                admin,
                "remittanceReference=" + Objects.toString(entry.getRemittanceReference(), ""));
        return commissionView(entry);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> adminLedger() {
        return commissions.findAllByOrderByCreatedAtDesc().stream().map(this::commissionView).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> adminLeads() {
        return leads.findAllByOrderByCreatedAtDesc().stream()
                .map(l -> {
                    Map<String, Object> row = leadView(l);
                    row.put("partnerName", l.getPartner().getFullName());
                    row.put("partnerEmail", l.getPartner().getEmail());
                    return row;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> adminAudit() {
        return auditLogs.findAllByOrderByCreatedAtDesc().stream()
                .map(a -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", a.getId());
                    row.put("entityType", a.getEntityType());
                    row.put("entityId", a.getEntityId());
                    row.put("action", a.getAction());
                    row.put("actor", a.getActor());
                    row.put("details", a.getDetails());
                    row.put("createdAt", a.getCreatedAt());
                    return row;
                })
                .toList();
    }

    private AdmissionPartner approvedByEmail(String email) {
        AdmissionPartner partner =
                partners
                        .findByUser_EmailIgnoreCase(email)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.FORBIDDEN, "Approved admission partner access is required."));
        if (!"APPROVED".equals(partner.getStatus()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Partner access is not active.");
        return partner;
    }

    private AdmissionPartner partner(Long id) {
        return partners
                .findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner enquiry not found."));
    }

    private String newCode() {
        String code;
        do {
            code =
                    "EC"
                            + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 10)
                            .toUpperCase(Locale.ROOT);
        } while (partners.existsByReferralCode(code));
        return code;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private List<String> requestedCollegeNames(PartnerInterestRequest request) {
        List<String> supplied = request.collegeNames();
        if (supplied == null || supplied.isEmpty()) {
            String collegeName = clean(request.collegeName());
            return collegeName == null ? List.of() : List.of(collegeName);
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String value : supplied) {
            String collegeName = clean(value);
            if (collegeName != null)
                unique.putIfAbsent(collegeName.toLowerCase(Locale.ROOT), collegeName);
        }
        return new ArrayList<>(unique.values());
    }

    private List<String> partnerCollegeNames(AdmissionPartner partner) {
        List<String> storedNames = partner.getCollegeNames();
        if (storedNames != null && !storedNames.isEmpty())
            return new ArrayList<>(storedNames);
        String collegeName = clean(partner.getCollegeName());
        return collegeName == null ? List.of() : List.of(collegeName);
    }

    private String phoneNumberWithoutCountryCode(String phone) {
        String normalizedPhone = phone == null ? "" : phone.trim();
        String digits = normalizedPhone.replaceAll("\\D", "");
        boolean internationalPrefix = normalizedPhone.startsWith("+") || normalizedPhone.startsWith("00");
        if (normalizedPhone.startsWith("00") && digits.startsWith("00"))
            digits = digits.substring(2);
        if (internationalPrefix && digits.length() > 10 && digits.length() <= 13)
            digits = digits.substring(digits.length() - 10);
        if (digits.length() < 7 || digits.length() > 15)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The partner phone number must contain 7 to 15 digits.");
        return digits;
    }

    private void audit(String action, String type, Long id, String actor, String details) {
        ReferralAuditLog row = new ReferralAuditLog();
        row.setAction(action);
        row.setEntityType(type);
        row.setEntityId(id);
        row.setActor(actor);
        row.setDetails(details);
        auditLogs.save(row);
    }

    private Map<String, Object> partnerView(AdmissionPartner p) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", p.getId());
        row.put("fullName", p.getFullName());
        row.put("email", p.getEmail());
        row.put("phone", p.getPhone());
        row.put("experience", p.getExperience());
        row.put("collegeName", p.getCollegeName());
        row.put("collegeNames", partnerCollegeNames(p));
        row.put("partnerSharePercent", p.getPartnerSharePercent());
        row.put("directPartnerSharePercent", p.getDirectPartnerSharePercent());
        row.put("status", p.getStatus());
        row.put("referralCode", p.getReferralCode());
        row.put("userEmail", p.getUser() == null ? null : p.getUser().getEmail());
        row.put("parentId", p.getParent() == null ? null : p.getParent().getId());
        row.put("subpartnersAllowed", p.isSubpartnersAllowed());
        row.put("createdAt", p.getCreatedAt());
        return row;
    }

    private Map<String, Object> partnerSummaryView(AdmissionPartner p) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", p.getId());
        row.put("fullName", p.getFullName());
        row.put("email", p.getEmail());
        row.put("status", p.getStatus());
        return row;
    }

    private Map<String, Object> leadView(ReferralLead l) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", l.getId());
        row.put("studentName", l.getStudentName());
        row.put("studentEmail", l.getStudentEmail());
        row.put("studentPhone", l.getStudentPhone());
        row.put("institutionInterest", l.getInstitutionInterest());
        row.put("collegeId", l.getCollege() == null ? null : l.getCollege().getId());
        row.put(
                "collegeName",
                l.getCollege() == null ? l.getInstitutionInterest() : l.getCollege().getName());
        row.put("collegeCity", l.getCollege() == null ? null : l.getCollege().getCity());
        row.put("courseInterest", l.getCourseInterest());
        row.put("status", l.getStatus());
        row.put("createdAt", l.getCreatedAt());
        return row;
    }

    private Map<String, Object> commissionView(ReferralCommission c) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", c.getId());
        row.put("partnerName", c.getPartner().getFullName());
        row.put("partnerEmail", c.getPartner().getEmail());
        row.put(
                "directPartnerName",
                c.getDirectPartner() == null ? null : c.getDirectPartner().getFullName());
        row.put("leadId", c.getLead().getId());
        row.put("institutionalAmount", c.getInstitutionalAmount());
        row.put("partnerSharePercent", c.getPartnerSharePercent());
        row.put("partnerAmount", c.getPartnerAmount());
        row.put("directPartnerSharePercent", c.getDirectPartnerSharePercent());
        row.put("directPartnerAmount", c.getDirectPartnerAmount());
        row.put("platformAmount", c.getPlatformAmount());
        row.put("status", c.getStatus());
        row.put("idempotencyKey", c.getIdempotencyKey());
        row.put("institutionReference", c.getInstitutionReference());
        row.put("remittanceReference", c.getRemittanceReference());
        row.put("createdAt", c.getCreatedAt());
        return row;
    }
}

