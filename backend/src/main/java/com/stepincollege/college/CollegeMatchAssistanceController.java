package com.stepincollege.college;

import com.stepincollege.enquiry.EnquiryIntakeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/college-match/assistance")
public class CollegeMatchAssistanceController {
    private final EnquiryIntakeService enquiries;
    public CollegeMatchAssistanceController(EnquiryIntakeService enquiries){this.enquiries=enquiries;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> submit(@Valid @RequestBody AssistanceRequest body,HttpServletRequest request){
        String source=body.collegeName()!=null?"COLLEGE_MATCH":"ADMISSION_HELP";
        return enquiries.submit(source,new EnquiryIntakeService.Lead(body.studentName(),body.email(),body.phone(),body.collegeId(),body.collegeName(),body.universityName(),body.collegeLocation(),body.course(),"College match admission assistance",null,null,null,null,null,body.class10(),body.class12(),body.stream(),body.exam(),body.examScore(),body.course(),body.location(),null),request);
    }
    public record AssistanceRequest(Long collegeId,@NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal class10,@NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal class12,@NotBlank String stream,@NotBlank String exam,BigDecimal examScore,@NotBlank String course,@NotBlank String location,String studentName,@Email String email,String phone,String collegeName,String universityName,String collegeLocation){}
}
