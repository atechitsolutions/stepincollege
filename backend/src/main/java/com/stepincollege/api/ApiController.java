package com.stepincollege.api;

import com.stepincollege.college.*;
import com.stepincollege.enquiry.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;

@RestController @RequestMapping("/api/v1")
public class ApiController {
    private final CollegeRepository colleges; private final EnquiryIntakeService enquiryIntake;
    public ApiController(CollegeRepository colleges,EnquiryIntakeService enquiryIntake){this.colleges=colleges;this.enquiryIntake=enquiryIntake;}
    @GetMapping("/health") public Map<String,Object> health(){return Map.of("status","ok","service","step-in-college-api","time",Instant.now());}
    @GetMapping("/colleges") public Page<College> colleges(@RequestParam(required=false) String q,@RequestParam(required=false) String state,@RequestParam(required=false) String city,@RequestParam(required=false) String type,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size,@RequestParam(defaultValue="name,asc") String sort){
        String[] fields=sort.split(","); String field=Set.of("name","city","state").contains(fields[0])?fields[0]:"name"; Sort.Direction direction=fields.length>1&&fields[1].equalsIgnoreCase("desc")?Sort.Direction.DESC:Sort.Direction.ASC;
        return colleges.search(blank(q),blank(state),blank(city),blank(type),PageRequest.of(Math.max(0,page),Math.min(Math.max(1,size),100),Sort.by(direction,field)));
    }
    @GetMapping("/colleges/{slug}") public College college(@PathVariable String slug){return colleges.findAll().stream().filter(c->c.getDeletedAt()==null&&c.getSlug().equals(slug)&&c.getVerificationStatus().equals("VERIFIED")).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"College not found"));}
    @PostMapping("/enquiries") public ResponseEntity<?> createEnquiry(@Valid @RequestBody EnquiryRequest request,HttpServletRequest servletRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(enquiryIntake.submit("ADMISSION_HELP",EnquiryIntakeService.Lead.collegeContact(request.studentName(),request.email(),request.phone(),request.collegeId(),request.message(),request.state(),request.city(),request.qualification(),request.passingYear(),request.preferredAdmissionYear()),servletRequest));
    }
    @GetMapping("/meta") public Map<String,Object> meta(){return Map.of("name","STEP IN COLLEGE","apiVersion","v1","integrations",Map.of("payments","not_configured","authentication","email_password","messaging","not_configured"));}
    private static String blank(String s){return s==null||s.isBlank()?null:s.trim();}
    public record EnquiryRequest(@NotNull Long collegeId,@NotBlank @Size(max=160) String studentName,@NotBlank @Email @Size(max=254) String email,@NotBlank @Pattern(regexp="[+0-9 ()-]{8,20}") String phone,@Size(max=100) String state,@Size(max=100) String city,@Size(max=120) String qualification,@Min(1950) @Max(2100) Integer passingYear,@Min(2020) @Max(2100) Integer preferredAdmissionYear,@Size(max=2000) String message){}
}
