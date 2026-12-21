package com.stepincollege.college;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/college-match/assistance")
public class CollegeMatchAssistanceController {
    private final AuthService auth; private final CollegeRepository colleges; private final JdbcTemplate jdbc; private final JavaMailSender mail;
    @Value("${app.mail.username:}") private String sender;
    @Value("${app.mail.admin-email:}") private String admin;
    public CollegeMatchAssistanceController(AuthService auth,CollegeRepository colleges,JdbcTemplate jdbc,JavaMailSender mail){this.auth=auth;this.colleges=colleges;this.jdbc=jdbc;this.mail=mail;}
    @PostMapping public void send(@Valid @RequestBody AssistanceRequest body,HttpServletRequest request){
        var student=auth.currentAccount(request);
        if(sender.isBlank()||admin.isBlank())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Admission assistance is currently unavailable. Please try again later.");
        String college="Admission team assistance requested";
        if(body.collegeId()!=null){var c=colleges.findById(body.collegeId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"College not found"));college=c.getName()+"\nUniversity: "+jdbc.query("SELECT name FROM universities WHERE id=(SELECT university_id FROM colleges WHERE id=?)",rs->rs.next()?rs.getString(1):"",c.getId())+"\nLocation: "+c.getCity()+", "+c.getState()+"\nSelected course: "+body.course();}
        var message=new SimpleMailMessage();message.setFrom(sender);message.setTo(admin);message.setSubject("New Admission Assistance Request – "+student.name());message.setText("A student is interested in getting admission assistance. Please contact the student.\n\nStudent Name: "+student.name()+"\nStudent Email: "+student.email()+"\nClass 10: "+body.class10()+"%\nClass 12: "+body.class12()+"%\nStream: "+body.stream()+"\nEntrance exam: "+body.exam()+"\nExam score: "+body.examScore()+"\nPreferred course: "+body.course()+"\n\nCollege: "+college);mail.send(message);
    }
    public record AssistanceRequest(Long collegeId,@NotNull @DecimalMin("0") @DecimalMax("100") Double class10,@NotNull @DecimalMin("0") @DecimalMax("100") Double class12,@NotBlank String stream,@NotBlank String exam,Double examScore,@NotBlank String course){}
}
