package com.stepincollege.college;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import java.sql.Types;

@Entity @Table(name="colleges")
public class College {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String slug;
    @Column(name="institution_type", nullable=false) private String institutionType;
    private String ownership;
    @Column(nullable=false) private String city;
    private String district;
    @Column(nullable=false) private String state;
    @Column(length=500) private String address;
    @JdbcTypeCode(Types.LONGVARCHAR)
    @Column(columnDefinition="TEXT") private String description;
    @Column(name="official_website") private String officialWebsite;
    @Column(name="source_url") private String sourceUrl;
    @Column(name="verification_status", nullable=false) private String verificationStatus="UNVERIFIED";
    @Column(name="admission_status", nullable=false) private String admissionStatus="UNKNOWN";
    @Column(name="college_category") private String collegeCategory;
    @Column(name="place_area", length=300) private String placeArea;
    @Column(name="rank_note", length=300) private String rankNote;
    @Column(name="entrance_exam", length=500) private String entranceExam;
    @Column(name="main_courses", length=1000) private String mainCourses;
    @Column(name="data_note", length=1000) private String dataNote;
    @Column(name="campus_image_url", length=1000) private String campusImageUrl;
    @Column(name="image_source_url", length=1000) private String imageSourceUrl;
    @Column(name="commission_amount", precision=14, scale=2) private java.math.BigDecimal commissionAmount;
    @Column(name="deleted_at") private Instant deletedAt;
    public College(){}
    public void setName(String v){name=v;} public void setSlug(String v){slug=v;} public void setInstitutionType(String v){institutionType=v;} public void setOwnership(String v){ownership=v;} public void setCity(String v){city=v;} public void setDistrict(String v){district=v;} public void setState(String v){state=v;} public void setAddress(String v){address=v;} public void setDescription(String v){description=v;} public void setOfficialWebsite(String v){officialWebsite=v;} public void setSourceUrl(String v){sourceUrl=v;} public void setVerificationStatus(String v){verificationStatus=v;} public void setAdmissionStatus(String v){admissionStatus=v;} public void setCollegeCategory(String v){collegeCategory=v;} public void setPlaceArea(String v){placeArea=v;} public void setRankNote(String v){rankNote=v;} public void setEntranceExam(String v){entranceExam=v;} public void setMainCourses(String v){mainCourses=v;} public void setDataNote(String v){dataNote=v;} public void setCampusImageUrl(String v){campusImageUrl=v;} public void setImageSourceUrl(String v){imageSourceUrl=v;} public void setDeletedAt(Instant v){deletedAt=v;}
    public Long getId(){return id;} public String getName(){return name;} public String getSlug(){return slug;} public java.math.BigDecimal getCommissionAmount(){return commissionAmount;} public void setCommissionAmount(java.math.BigDecimal value){commissionAmount=value;}
    public String getInstitutionType(){return institutionType;} public String getOwnership(){return ownership;}
    public String getCity(){return city;} public String getDistrict(){return district;} public String getState(){return state;} public String getAddress(){return address;} public String getDescription(){return description;}
    public String getOfficialWebsite(){return officialWebsite;} public String getSourceUrl(){return sourceUrl;}
    public String getVerificationStatus(){return verificationStatus;} public String getAdmissionStatus(){return admissionStatus;}
    public String getCollegeCategory(){return collegeCategory;} public String getPlaceArea(){return placeArea;} public String getRankNote(){return rankNote;} public String getEntranceExam(){return entranceExam;} public String getMainCourses(){return mainCourses;} public String getDataNote(){return dataNote;} public String getCampusImageUrl(){return campusImageUrl;} public String getImageSourceUrl(){return imageSourceUrl;} public Instant getDeletedAt(){return deletedAt;}
}
