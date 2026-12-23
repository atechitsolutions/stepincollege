package com.stepincollege.enquiry;

import com.stepincollege.college.College;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="enquiries")
public class Enquiry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="public_id", nullable=false, unique=true, length=16) private String publicId;
    @ManyToOne @JoinColumn(name="college_id") private College college;
    @Column(name="student_name", nullable=false) private String studentName;
    @Column(nullable=false) private String email;
    @Column(nullable=false) private String phone;
    private String state; private String city;
    @Column(name="qualification") private String qualification;
    @Column(name="passing_year") private Integer passingYear;
    @Column(name="preferred_admission_year") private Integer preferredAdmissionYear;
    @Column(length=2000) private String message;
    @Column(nullable=false) private String status="NEW";
    @Column(nullable=false) private String source="OTHER";
    @Column(name="student_id") private Long studentId;
    @Column(name="student_email") private String studentEmail;
    @Column(name="class10_percentage") private java.math.BigDecimal class10Percentage;
    @Column(name="class12_percentage") private java.math.BigDecimal class12Percentage;
    private String stream;
    @Column(name="entrance_exam") private String entranceExam;
    @Column(name="entrance_score") private java.math.BigDecimal entranceScore;
    @Column(name="preferred_course") private String preferredCourse;
    @Column(name="preferred_location") private String preferredLocation;
    @Column(name="college_name") private String collegeName;
    @Column(name="university_name") private String universityName;
    @Column(name="college_location") private String collegeLocation;
    @Column(name="selected_course") private String selectedCourse;
    @Column(name="admin_notes", columnDefinition="TEXT") private String adminNotes;
    @Column(name="page_url") private String pageUrl;
    @Column(name="ip_address") private String ipAddress;
    @Column(name="user_agent") private String userAgent;
    @Column(name="email_sent", nullable=false) private boolean emailSent;
    @Column(name="email_error", columnDefinition="TEXT") private String emailError;
    @Column(name="assigned_to") private Long assignedTo;
    @Column(name="updated_at", insertable=false, updatable=false) private Instant updatedAt;
    @Column(name="deleted_at") private Instant deletedAt;
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    protected Enquiry(){}
    public Enquiry(String publicId, College college, String studentName, String email, String phone, String state, String city, String qualification, Integer passingYear, Integer preferredAdmissionYear, String message) {
        this.publicId=publicId; this.college=college; this.studentName=studentName; this.email=email; this.phone=phone; this.state=state; this.city=city; this.qualification=qualification; this.passingYear=passingYear; this.preferredAdmissionYear=preferredAdmissionYear; this.message=message;
    }
    public Long getId(){return id;} public String getPublicId(){return publicId;} public College getCollege(){return college;} public String getStudentName(){return studentName;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getState(){return state;} public String getCity(){return city;} public String getQualification(){return qualification;} public Integer getPassingYear(){return passingYear;} public Integer getPreferredAdmissionYear(){return preferredAdmissionYear;} public String getMessage(){return message;} public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
    public String getSource(){return source;} public Long getStudentId(){return studentId;} public String getStudentEmail(){return studentEmail;} public java.math.BigDecimal getClass10Percentage(){return class10Percentage;} public java.math.BigDecimal getClass12Percentage(){return class12Percentage;} public String getStream(){return stream;} public String getEntranceExam(){return entranceExam;} public java.math.BigDecimal getEntranceScore(){return entranceScore;} public String getPreferredCourse(){return preferredCourse;} public String getPreferredLocation(){return preferredLocation;} public String getCollegeName(){return collegeName;} public String getUniversityName(){return universityName;} public String getCollegeLocation(){return collegeLocation;} public String getSelectedCourse(){return selectedCourse;} public String getAdminNotes(){return adminNotes;} public String getPageUrl(){return pageUrl;} public String getIpAddress(){return ipAddress;} public String getUserAgent(){return userAgent;} public boolean isEmailSent(){return emailSent;} public String getEmailError(){return emailError;} public Long getAssignedTo(){return assignedTo;} public Instant getUpdatedAt(){return updatedAt;} public Instant getDeletedAt(){return deletedAt;}
    public void update(College college,String studentName,String email,String phone,String state,String city,String qualification,Integer passingYear,Integer preferredAdmissionYear,String message,String status){this.college=college;this.studentName=studentName;this.email=email;this.phone=phone;this.state=state;this.city=city;this.qualification=qualification;this.passingYear=passingYear;this.preferredAdmissionYear=preferredAdmissionYear;this.message=message;this.status=status;}
}
