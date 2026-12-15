package com.stepincollege.enquiry;

import com.stepincollege.auth.AuthService;
import com.stepincollege.college.College;
import com.stepincollege.college.CollegeRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@Profile("local")
@RequestMapping("/api/v1/admin/enquiries")
public class EnquiryAdminController {
    private final EnquiryRepository enquiries;
    private final CollegeRepository colleges;
    private final AuthService auth;

    public EnquiryAdminController(EnquiryRepository enquiries, CollegeRepository colleges,AuthService auth) {
        this.enquiries = enquiries;
        this.colleges = colleges;
        this.auth=auth;
    }

    @GetMapping
    public List<Enquiry> list(HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        return enquiries.findAllByOrderByCreatedAtDesc();
    }

    @PutMapping("/{id}")
    public Enquiry update(@PathVariable long id, @Valid @RequestBody EnquiryDraft draft,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        Enquiry enquiry = enquiries.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enquiry not found"));
        College college = colleges.findById(draft.collegeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "College not found"));
        enquiry.update(college, draft.studentName().trim(), draft.email().trim(), draft.phone().trim(),
                draft.state(), draft.city(), draft.qualification(), draft.passingYear(),
                draft.preferredAdmissionYear(), draft.message(), draft.status());
        return enquiries.save(enquiry);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id,HttpServletRequest request) {
        auth.requireRole(request,"ADMIN");
        if (!enquiries.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Enquiry not found");
        enquiries.deleteById(id);
    }

    public record EnquiryDraft(
            @NotNull Long collegeId,
            @NotBlank @Size(max = 160) String studentName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = "[+0-9 ()-]{8,20}") String phone,
            @Size(max = 100) String state,
            @Size(max = 100) String city,
            @Size(max = 120) String qualification,
            Integer passingYear,
            Integer preferredAdmissionYear,
            @Size(max = 2000) String message,
            @NotBlank @Pattern(regexp = "NEW|CONTACTED|FOLLOW_UP|INTERESTED|APPLICATION_STARTED|CONVERTED|CLOSED|REJECTED") String status
    ) {}
}
