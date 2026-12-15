package com.stepincollege.faculty;

import com.stepincollege.auth.AuthService;
import com.stepincollege.auth.UserAccount;
import com.stepincollege.auth.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/faculty")
public class FacultyProfileController {
    private static final long MIN_RATE_PAISE = 1000;
    private static final long MAX_RATE_PAISE = 500000;
    private final FacultyProfileRepository profiles;
    private final UserAccountRepository users;
    private final AuthService auth;
    private final JdbcTemplate jdbc;

    public FacultyProfileController(FacultyProfileRepository profiles, UserAccountRepository users, AuthService auth, JdbcTemplate jdbc) {
        this.profiles=profiles; this.users=users; this.auth=auth; this.jdbc=jdbc;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public FacultyView register(@Valid @RequestBody Registration body, HttpServletRequest request, HttpServletResponse response) {
        if (!body.password().equals(body.confirmPassword())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"passwords_do_not_match");
        validateRate(body.consultationRatePaise());
        Long id=auth.registerFaculty(body.name(),body.email(),body.phone(),body.password(),request,response);
        FacultyProfile profile=new FacultyProfile(id); profile.update(body.profile()); profile.setRate(body.consultationRatePaise());
        FacultyProfile saved=profiles.save(profile);
        jdbc.update("INSERT INTO faculty_rate_history(faculty_id,rate_paise) VALUES (?,?)",id,body.consultationRatePaise());
        return view(saved, users.findById(id).orElseThrow());
    }

    @GetMapping("/directory")
    @Transactional(readOnly=true)
    public List<FacultyView> directory() {
        return profiles.findByVerificationStatusOrderByUpdatedAtDesc("APPROVED").stream()
                .map(p -> publicView(p, users.findById(p.getUserId()).orElseThrow())).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly=true)
    public FacultyView getPublic(@PathVariable Long id) {
        FacultyProfile p=profiles.findByUserIdAndVerificationStatus(id,"APPROVED")
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Faculty profile not found"));
        return publicView(p,users.findById(id).orElseThrow());
    }

    @GetMapping("/me")
    @Transactional(readOnly=true)
    public FacultyView me(HttpServletRequest request) { Long id=auth.requireRole(request,"FACULTY"); return view(requireProfile(id),users.findById(id).orElseThrow()); }

    @PutMapping("/profile")
    @Transactional
    public FacultyView update(@Valid @RequestBody ProfileDraft body,HttpServletRequest request) {
        Long id=auth.requireRole(request,"FACULTY"); FacultyProfile p=requireProfile(id); p.update(body);
        return view(profiles.save(p),users.findById(id).orElseThrow());
    }

    @PutMapping("/pricing")
    @Transactional
    public FacultyView pricing(@Valid @RequestBody PricingDraft body,HttpServletRequest request) {
        Long id=auth.requireRole(request,"FACULTY"); FacultyProfile p=requireProfile(id);
        validateRate(body.ratePaise());
        if(p.getConsultationRatePaise()!=body.ratePaise()) jdbc.update("INSERT INTO faculty_rate_history(faculty_id,rate_paise) VALUES (?,?)",id,body.ratePaise());
        p.setRate(body.ratePaise());
        return view(profiles.save(p),users.findById(id).orElseThrow());
    }

    @PutMapping("/availability")
    @Transactional
    public FacultyView availability(@Valid @RequestBody AvailabilityDraft body,HttpServletRequest request) {
        Long id=auth.requireRole(request,"FACULTY"); FacultyProfile p=requireProfile(id); p.setAvailability(body.status());
        return view(profiles.save(p),users.findById(id).orElseThrow());
    }

    @RestController
    @Profile("local")
    @RequestMapping("/api/v1/admin/faculty")
    public static class LocalAdminController {
        private final FacultyProfileRepository profiles; private final UserAccountRepository users; private final AuthService auth; private final JdbcTemplate jdbc;
        public LocalAdminController(FacultyProfileRepository profiles,UserAccountRepository users,AuthService auth,JdbcTemplate jdbc){this.profiles=profiles;this.users=users;this.auth=auth;this.jdbc=jdbc;}
        @GetMapping @Transactional(readOnly=true)
        public List<FacultyView> list(HttpServletRequest request){auth.requireRole(request,"ADMIN");return profiles.findAll().stream().map(p->view(p,users.findById(p.getUserId()).orElseThrow())).toList();}
        @PostMapping("/{id}/status") @Transactional
        public FacultyView status(@PathVariable Long id,@Valid @RequestBody VerificationDraft body,HttpServletRequest request){
            auth.requireRole(request,"ADMIN");
            if(!List.of("UNDER_REVIEW","APPROVED","REJECTED","SUSPENDED").contains(body.status())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid faculty status");
            FacultyProfile p=profiles.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Faculty profile not found"));
            String previous=p.getVerificationStatus();p.verify(body.status(),body.notes()); if("APPROVED".equals(body.status()))p.setAvailability("OFFLINE");
            String auditNotes=body.notes()==null?"":body.notes();if(auditNotes.length()>900)auditNotes=auditNotes.substring(0,900);
            jdbc.update("INSERT INTO admin_audit_logs(actor_id,event_type,entity_type,entity_id,details) VALUES (?,?,?,?,?)",auth.requireRole(request,"ADMIN"),"FACULTY_VERIFICATION_"+body.status(),"FACULTY_PROFILE",String.valueOf(id),"previous="+previous+"; notes="+auditNotes);
            return view(profiles.save(p),users.findById(id).orElseThrow());
        }
    }

    private FacultyProfile requireProfile(Long id){return profiles.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"faculty_profile_required"));}
    private static void validateRate(long rate){if(rate<MIN_RATE_PAISE||rate>MAX_RATE_PAISE)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Consultation rate must be between ₹10 and ₹5,000 per 15 minutes");}
    private static FacultyView view(FacultyProfile p,UserAccount u){return new FacultyView(p.getUserId(),u.getFullName(),p.getPhone(),p.getInstitutionName(),p.getDepartment(),p.getDesignation(),p.getSubjectSpecialization(),p.getQualification(),p.getQualificationUniversity(),p.getExperienceYears(),p.getBiography(),p.getLanguages(),p.getCity(),p.getState(),p.getProfilePhotoUrl(),p.getConsultationRatePaise(),p.getAvailabilityStatus(),p.getVerificationStatus(),p.getVerificationNotes(),p.getCreatedAt(),p.getUpdatedAt());}
    private static FacultyView publicView(FacultyProfile p,UserAccount u){FacultyView v=view(p,u);return new FacultyView(v.id(),v.name(),null,v.institutionName(),v.department(),v.designation(),v.subjectSpecialization(),v.qualification(),v.qualificationUniversity(),v.experienceYears(),v.biography(),v.languages(),v.city(),v.state(),v.profilePhotoUrl(),v.consultationRatePaise(),v.availabilityStatus(),v.verificationStatus(),null,v.createdAt(),v.updatedAt());}

    public record ProfileDraft(@NotBlank @Size(max=20) String phone,@NotBlank @Size(max=240) String institutionName,
        @NotBlank @Size(max=160) String department,@NotBlank @Size(max=120) String designation,
        @NotBlank @Size(max=180) String subjectSpecialization,@NotBlank @Size(max=180) String qualification,
        @Size(max=240) String qualificationUniversity,@NotNull @DecimalMin("0") @DecimalMax("80") Double experienceYears,
        @NotBlank @Size(max=5000) String biography,@Size(max=500) String languages,@Size(max=100) String city,
        @Size(max=100) String state,@Size(max=1000) String profilePhotoUrl) {}
    public record Registration(@NotBlank @Size(max=160) String name,@NotBlank @Email @Size(max=254) String email,
        @NotBlank @Pattern(regexp="[+0-9 ()-]{8,20}") String phone,@NotBlank @Size(min=10,max=72) String password,
        @NotBlank @Size(min=10,max=72) String confirmPassword,@NotNull @Min(1000) @Max(500000) Long consultationRatePaise,
        @NotBlank @Size(max=240) String institutionName,@NotBlank @Size(max=160) String department,
        @NotBlank @Size(max=120) String designation,@NotBlank @Size(max=180) String subjectSpecialization,
        @NotBlank @Size(max=180) String qualification,@Size(max=240) String qualificationUniversity,
        @NotNull @DecimalMin("0") @DecimalMax("80") Double experienceYears,@NotBlank @Size(max=5000) String biography,
        @Size(max=500) String languages,@Size(max=100) String city,@Size(max=100) String state,@Size(max=1000) String profilePhotoUrl) {
        ProfileDraft profile(){return new ProfileDraft(phone,institutionName,department,designation,subjectSpecialization,qualification,qualificationUniversity,experienceYears,biography,languages,city,state,profilePhotoUrl);}
    }
    public record PricingDraft(@Min(1000) @Max(500000) long ratePaise) {}
    public record AvailabilityDraft(@Pattern(regexp="ONLINE|OFFLINE|BUSY") String status) {}
    public record VerificationDraft(@NotBlank String status,@Size(max=1000) String notes) {}
    public record FacultyView(Long id,String name,String phone,String institutionName,String department,String designation,String subjectSpecialization,String qualification,String qualificationUniversity,Double experienceYears,String biography,String languages,String city,String state,String profilePhotoUrl,long consultationRatePaise,String availabilityStatus,String verificationStatus,String verificationNotes,Instant createdAt,Instant updatedAt) {}
}
