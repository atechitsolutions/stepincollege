package com.stepincollege.enquiry;

import com.stepincollege.college.College;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="enquiries")
public class Enquiry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="public_id", nullable=false, unique=true, length=16) private String publicId;
    @ManyToOne(optional=false) @JoinColumn(name="college_id") private College college;
    @Column(name="student_name", nullable=false) private String studentName;
    @Column(nullable=false) private String email;
    @Column(nullable=false) private String phone;
    private String state; private String city;
    @Column(name="qualification") private String qualification;
    @Column(name="passing_year") private Integer passingYear;
    @Column(name="preferred_admission_year") private Integer preferredAdmissionYear;
    @Column(length=2000) private String message;
    @Column(nullable=false) private String status="NEW";
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    protected Enquiry(){}
    public Enquiry(String publicId, College college, String studentName, String email, String phone, String state, String city, String qualification, Integer passingYear, Integer preferredAdmissionYear, String message) {
        this.publicId=publicId; this.college=college; this.studentName=studentName; this.email=email; this.phone=phone; this.state=state; this.city=city; this.qualification=qualification; this.passingYear=passingYear; this.preferredAdmissionYear=preferredAdmissionYear; this.message=message;
    }
    public Long getId(){return id;} public String getPublicId(){return publicId;} public College getCollege(){return college;} public String getStudentName(){return studentName;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getState(){return state;} public String getCity(){return city;} public String getQualification(){return qualification;} public Integer getPassingYear(){return passingYear;} public Integer getPreferredAdmissionYear(){return preferredAdmissionYear;} public String getMessage(){return message;} public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
    public void update(College college,String studentName,String email,String phone,String state,String city,String qualification,Integer passingYear,Integer preferredAdmissionYear,String message,String status){this.college=college;this.studentName=studentName;this.email=email;this.phone=phone;this.state=state;this.city=city;this.qualification=qualification;this.passingYear=passingYear;this.preferredAdmissionYear=preferredAdmissionYear;this.message=message;this.status=status;}
}
