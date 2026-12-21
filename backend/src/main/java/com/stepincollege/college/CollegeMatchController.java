package com.stepincollege.college;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/college-match")
public class CollegeMatchController {
    private final JdbcTemplate jdbc;
    private final AuthService auth;
    public CollegeMatchController(JdbcTemplate jdbc, AuthService auth) { this.jdbc=jdbc; this.auth=auth; }

    @GetMapping("/courses")
    public List<String> courses() { return jdbc.queryForList("SELECT DISTINCT name FROM courses ORDER BY name", String.class); }

    @PostMapping
    public List<Match> predict(@Valid @RequestBody MatchRequest body, HttpServletRequest request) {
        auth.requireUserId(request);
        String location=body.location().equals("All India")?null:body.location();
        List<Match> results=jdbc.query("SELECT c.id,c.name,c.city,c.state,c.place_area,c.official_website,c.admission_status,u.name,co.name,cc.eligibility,cc.min_class10_percent,cc.min_class12_percent,cc.allowed_streams,cc.accepted_exam,cc.min_exam_score FROM college_courses cc JOIN colleges c ON c.id=cc.college_id JOIN courses co ON co.id=cc.course_id LEFT JOIN universities u ON u.id=c.university_id WHERE c.deleted_at IS NULL AND LOWER(co.name)=LOWER(?) AND (? IS NULL OR LOWER(c.state)=LOWER(?))", (rs,n)->{
            String eligibility=rs.getString(10), streams=rs.getString(13), exam=rs.getString(14); Number n10=(Number)rs.getObject(11),n12=(Number)rs.getObject(12),ne=(Number)rs.getObject(15); Double min10=n10==null?null:n10.doubleValue(),min12=n12==null?null:n12.doubleValue(),minExam=ne==null?null:ne.doubleValue();
            boolean defined=min10!=null&&min12!=null&&streams!=null&&!streams.isBlank()&&eligibility!=null&&!eligibility.isBlank();
            boolean eligible=defined&&body.class10()>=min10&&body.class12()>=min12&&Arrays.stream(streams.split(",")).anyMatch(s->s.trim().equalsIgnoreCase(body.stream()))&&(!examRequired(exam)||Objects.equals(exam,body.exam())&&minExam!=null&&body.examScore()!=null&&body.examScore()>=minExam);
            return new Match(rs.getLong(1),rs.getString(2),rs.getString(8),rs.getString(3),rs.getString(4),rs.getString(5),rs.getString(9),eligibility,rs.getString(6),rs.getString(7),body.class10(),body.class12(),exam,eligible?"ELIGIBLE":"Eligibility needs verification",defined);
        },body.course(),location,location);
        if(results.isEmpty()) results=jdbc.query("SELECT c.id,c.name,c.city,c.state,c.place_area,c.official_website,c.admission_status,u.name,c.main_courses FROM colleges c LEFT JOIN universities u ON u.id=c.university_id WHERE c.deleted_at IS NULL AND c.main_courses IS NOT NULL AND LOWER(c.main_courses) LIKE LOWER(?) AND (? IS NULL OR LOWER(c.state)=LOWER(?))",(rs,n)->new Match(rs.getLong(1),rs.getString(2),rs.getString(8),rs.getString(3),rs.getString(4),rs.getString(5),body.course(),"Stored course listing: "+rs.getString(9),rs.getString(6),rs.getString(7),body.class10(),body.class12(),null,"Eligibility needs verification",false),"%"+body.course()+"%",location,location);
        return results;
    }
    private boolean examRequired(String exam){return exam!=null&&!exam.isBlank()&&!exam.equalsIgnoreCase("none");}

    public record MatchRequest(@NotNull @DecimalMin("0") @DecimalMax("100") Double class10,@NotNull @DecimalMin("0") @DecimalMax("100") Double class12,@NotBlank String stream,@NotBlank String exam,Double examScore,@NotBlank String course,@NotBlank String location){}
    public record Match(long id,String name,String university,String city,String state,String placeArea,String course,String eligibility,String website,String admissionStatus,double class10,double class12,String exam,String status,boolean criteriaComplete){}
}
