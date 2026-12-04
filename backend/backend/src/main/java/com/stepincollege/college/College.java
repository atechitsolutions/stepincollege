package com.stepincollege.college;

import jakarta.persistence.*;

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
    @Column(name="official_website") private String officialWebsite;
    @Column(name="source_url") private String sourceUrl;
    @Column(name="verification_status", nullable=false) private String verificationStatus="UNVERIFIED";
    @Column(name="admission_status", nullable=false) private String admissionStatus="UNKNOWN";
    public College(){}
    public void setName(String v){name=v;} public void setSlug(String v){slug=v;} public void setInstitutionType(String v){institutionType=v;} public void setOwnership(String v){ownership=v;} public void setCity(String v){city=v;} public void setDistrict(String v){district=v;} public void setState(String v){state=v;} public void setOfficialWebsite(String v){officialWebsite=v;} public void setSourceUrl(String v){sourceUrl=v;} public void setVerificationStatus(String v){verificationStatus=v;}
    public Long getId(){return id;} public String getName(){return name;} public String getSlug(){return slug;}
    public String getInstitutionType(){return institutionType;} public String getOwnership(){return ownership;}
    public String getCity(){return city;} public String getDistrict(){return district;} public String getState(){return state;}
    public String getOfficialWebsite(){return officialWebsite;} public String getSourceUrl(){return sourceUrl;}
    public String getVerificationStatus(){return verificationStatus;} public String getAdmissionStatus(){return admissionStatus;}
}
