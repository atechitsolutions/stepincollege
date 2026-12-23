package com.stepincollege.enquiry;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class EnquiryIntakeService {
    private final JdbcTemplate jdbc; private final AuthService auth; private final JavaMailSender mail;
    @Value("${app.mail.username:}") private String sender;
    @Value("${app.mail.admin-email:}") private String admin;
    @Value("${app.public-base-url:http://localhost:5173}") private String publicBaseUrl;
    public EnquiryIntakeService(JdbcTemplate jdbc,AuthService auth,JavaMailSender mail){this.jdbc=jdbc;this.auth=auth;this.mail=mail;}

    public Map<String,Object> submit(String source,Lead draft,HttpServletRequest request){
        AuthService.AccountResponse account=null;
        try { account=auth.currentAccount(request); } catch (ResponseStatusException ignored) {}
        String name=account==null?clean(draft.studentName()):account.name();
        String email=account==null?clean(draft.email()):account.email();
        Long studentId=account==null?null:account.id();
        if(name==null||email==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Student name and email are required");
        String phone=clean(draft.phone()),ip=request.getRemoteAddr();
        Integer recent=jdbc.queryForObject("SELECT COUNT(*) FROM enquiries WHERE deleted_at IS NULL AND created_at>=DATE_SUB(UTC_TIMESTAMP(),INTERVAL 1 HOUR) AND ((? IS NOT NULL AND ip_address=?) OR student_email=?)",Integer.class,ip,ip,email);
        if(recent!=null&&recent>=12) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Please wait before submitting another enquiry");
        Long duplicate=jdbc.query("SELECT id FROM enquiries WHERE deleted_at IS NULL AND created_at>=DATE_SUB(UTC_TIMESTAMP(),INTERVAL 10 MINUTE) AND student_email=? AND (phone <=> ?) AND source=? AND (college_id <=> ?) AND (preferred_course <=> ?) ORDER BY id DESC LIMIT 1",rs->rs.next()?rs.getLong(1):null,email,phone,source,draft.collegeId(),clean(draft.preferredCourse()));
        if(duplicate!=null) return response(duplicate,true);
        Long collegeId=draft.collegeId(); String collegeName=clean(draft.collegeName()),university=clean(draft.universityName()),collegeLocation=clean(draft.collegeLocation());
        if(collegeId!=null){List<Map<String,Object>> records=jdbc.queryForList("SELECT c.name,c.city,c.state,u.name AS university FROM colleges c LEFT JOIN universities u ON u.id=c.university_id WHERE c.id=? AND c.deleted_at IS NULL",collegeId);if(records.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND,"College not found");var c=records.get(0);collegeName=(String)c.get("name");university=(String)c.get("university");collegeLocation=String.join(", ",Arrays.asList((String)c.get("city"),(String)c.get("state")).stream().filter(Objects::nonNull).toList());}
        String publicId="SIC-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase(Locale.ROOT);
        Integer year=null;
        jdbc.update("INSERT INTO enquiries(public_id,college_id,student_id,student_name,email,student_email,phone,state,city,qualification,passing_year,preferred_admission_year,message,status,source,class10_percentage,class12_percentage,stream,entrance_exam,entrance_score,preferred_course,preferred_location,college_name,university_name,college_location,selected_course,admin_notes,page_url,ip_address,user_agent,email_sent) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,'NEW',?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, ?,FALSE)",publicId,collegeId,studentId,name,email,email,phone,clean(draft.state()),clean(draft.city()),clean(draft.qualification()),draft.passingYear(),draft.preferredAdmissionYear(),clean(draft.message()),source,draft.class10Percentage(),draft.class12Percentage(),clean(draft.stream()),clean(draft.entranceExam()),draft.entranceScore(),clean(draft.preferredCourse()),clean(draft.preferredLocation()),collegeName,university,collegeLocation,clean(draft.selectedCourse()),clean(draft.adminNotes()),truncate(request.getRequestURL()+""+(request.getQueryString()==null?"":"?"+request.getQueryString()),1000),truncate(ip,64),truncate(request.getHeader("User-Agent"),500));
        Long id=jdbc.queryForObject("SELECT id FROM enquiries WHERE public_id=?",Long.class,publicId);
        jdbc.update("INSERT INTO enquiry_status_history(enquiry_id,old_status,new_status,changed_by) VALUES (?,NULL,'NEW',?)",id,studentId);
        String emailError=null;boolean sent=false;
        try { if(sender==null||sender.isBlank()||admin==null||admin.isBlank()) throw new IllegalStateException("SMTP not configured"); SimpleMailMessage message=new SimpleMailMessage();message.setFrom(sender);message.setTo(admin);message.setSubject("New admission enquiry – "+name);message.setText("A student submitted an enquiry.\n\nName: "+name+"\nEmail: "+email+"\nPhone: "+phone+"\nClass 10: "+draft.class10Percentage()+"\nClass 12: "+draft.class12Percentage()+"\nStream: "+draft.stream()+"\nEntrance exam: "+draft.entranceExam()+"\nEntrance score: "+draft.entranceScore()+"\nCourse: "+draft.preferredCourse()+"\nLocation: "+draft.preferredLocation()+"\nCollege: "+collegeName+"\nUniversity: "+university+"\nCollege location: "+collegeLocation+"\nMessage: "+draft.message()+"\n\nOpen enquiry: "+publicBaseUrl+"/#admin-enquiries/"+id);mail.send(message);sent=true; }
        catch(Exception error){emailError=truncate(error.getMessage()==null?"Email could not be sent":error.getMessage(),4000);}
        jdbc.update("UPDATE enquiries SET email_sent=?,email_error=? WHERE id=?",sent,emailError,id);
        return response(id,false);
    }
    private Map<String,Object> response(Long id,boolean duplicate){Map<String,Object> result=new LinkedHashMap<>(jdbc.queryForMap("SELECT id,public_id AS enquiryId,status,created_at AS createdAt,email_sent AS emailSent FROM enquiries WHERE id=?",id));result.put("duplicate",duplicate);return result;}
    private static String clean(String value){return value==null||value.isBlank()?null:value.trim();}
    private static String truncate(String value,int max){return value==null?null:value.length()>max?value.substring(0,max):value;}
    public record Lead(String studentName,String email,String phone,Long collegeId,String collegeName,String universityName,String collegeLocation,String selectedCourse,String message,String state,String city,String qualification,Integer passingYear,Integer preferredAdmissionYear,java.math.BigDecimal class10Percentage,java.math.BigDecimal class12Percentage,String stream,String entranceExam,java.math.BigDecimal entranceScore,String preferredCourse,String preferredLocation,String adminNotes){
        public static Lead collegeContact(String name,String email,String phone,Long collegeId,String message,String state,String city,String qualification,Integer passingYear,Integer preferredYear){return new Lead(name,email,phone,collegeId,null,null,null,null,message,state,city,qualification,passingYear,preferredYear,null,null,null,null,null,null,null,null);}
        public static Lead counselling(String name,String email,String phone,String message){return new Lead(name,email,phone,null,null,null,null,null,message,null,null,null,null,null,null,null,null,null,null,null,null,null);}
    }
}
