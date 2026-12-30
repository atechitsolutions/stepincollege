package com.stepincollege.college;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/colleges")
public class CollegeAdminController {
    private final CollegeRepository colleges;
    private final AuthService auth;

    public CollegeAdminController(CollegeRepository colleges, AuthService auth) {
        this.colleges = colleges;
        this.auth = auth;
    }

    @GetMapping
    public List<College> list(HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return colleges.findAll().stream()
                .sorted(java.util.Comparator.comparing(College::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public College create(@Valid @RequestBody CollegeDraft draft,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        if (colleges.findBySlug(draft.slug().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A college with this slug already exists");
        }
        College college=apply(new College(), draft); return colleges.save(college);
    }

    @PutMapping("/{id}")
    public College update(@PathVariable long id, @Valid @RequestBody CollegeDraft draft,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        College college = colleges.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "College not found"));
        colleges.findBySlug(draft.slug().trim()).filter(existing -> !existing.getId().equals(id)).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A college with this slug already exists");
        });
        java.math.BigDecimal configuredCommission=college.getCommissionAmount(); College updated=apply(college, draft); updated.setCommissionAmount(configuredCommission); return colleges.save(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        College college = colleges.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "College not found"));
        college.setDeletedAt(Instant.now());
        colleges.save(college);
    }

    @GetMapping("/commission-prices")
    public List<java.util.Map<String,Object>> commissionPrices(HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return colleges.findAll().stream().sorted(java.util.Comparator.comparing(College::getName,String.CASE_INSENSITIVE_ORDER)).<java.util.Map<String,Object>>map(c -> {var row=new java.util.LinkedHashMap<String,Object>(); row.put("id",c.getId()); row.put("name",c.getName()); row.put("city",c.getCity()); row.put("state",c.getState()); row.put("commissionAmount",c.getCommissionAmount()); return row;}).toList();
    }

    @PutMapping("/{id}/commission-price")
    public java.util.Map<String,Object> commissionPrice(@PathVariable long id,@Valid @RequestBody CommissionPriceRequest body,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN"); College college=colleges.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"College not found")); college.setCommissionAmount(body.commissionAmount()); colleges.save(college); return java.util.Map.of("id",id,"commissionAmount",body.commissionAmount());
    }

    public record CommissionPriceRequest(@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin(value="0.01") java.math.BigDecimal commissionAmount) {}

    private static College apply(College college, CollegeDraft draft) {
        college.setName(draft.name().trim());
        college.setSlug(draft.slug().trim());
        college.setInstitutionType(draft.institutionType().trim());
        college.setOwnership(blankToNull(draft.ownership()));
        college.setCity(draft.city().trim());
        college.setDistrict(draft.district());
        college.setState(draft.state().trim());
        college.setAddress(draft.address());
        college.setDescription(draft.description());
        college.setOfficialWebsite(draft.officialWebsite());
        college.setSourceUrl(draft.sourceUrl());
        college.setVerificationStatus(draft.verificationStatus() == null ? "UNVERIFIED" : draft.verificationStatus());
        college.setAdmissionStatus(draft.admissionStatus() == null ? "UNKNOWN" : draft.admissionStatus());
        college.setCollegeCategory(draft.collegeCategory());
        college.setPlaceArea(draft.placeArea());
        college.setRankNote(draft.rankNote());
        college.setEntranceExam(draft.entranceExam());
        college.setMainCourses(draft.mainCourses());
        college.setDataNote(draft.dataNote());
        college.setCampusImageUrl(draft.campusImageUrl());
        college.setImageSourceUrl(draft.imageSourceUrl());
        if (draft.deleted() != null) college.setDeletedAt(draft.deleted() ? Instant.now() : null);
        return college;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public record CollegeDraft(
            @NotBlank @Size(max = 240) String name,
            @NotBlank @Pattern(regexp = "[a-z0-9-]{1,280}") String slug,
            @NotBlank @Size(max = 80) String institutionType,
            @Pattern(regexp = "GOVERNMENT|PRIVATE|OTHER|") String ownership,
            @NotBlank @Size(max = 100) String city,
            @Size(max = 100) String district,
            @NotBlank @Size(max = 100) String state,
            @Size(max = 500) String address,
            @Size(max = 60000) String description,
            @Size(max = 500) String officialWebsite,
            @Size(max = 500) String sourceUrl,
            @Pattern(regexp = "UNVERIFIED|REVIEWED|VERIFIED") String verificationStatus,
            @Pattern(regexp = "UNKNOWN|OPEN|CLOSED") String admissionStatus,
            @Size(max = 100) String collegeCategory,
            @Size(max = 300) String placeArea,
            @Size(max = 300) String rankNote,
            @Size(max = 500) String entranceExam,
            @Size(max = 1000) String mainCourses,
            @Size(max = 1000) String dataNote,
            @Size(max = 1000) String campusImageUrl,
            @Size(max = 1000) String imageSourceUrl,
            Boolean deleted
    ) {}
}
