package com.student.smartleadfinder.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "leads", indexes = {@Index(name="idx_lead_email_normalized", columnList="normalized_email", unique=true), @Index(name="idx_lead_industry", columnList="industry")})
public class Lead {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=140) private String companyName;
    @Column(nullable=false, length=140) private String contactName;
    @Column(nullable=false, length=254) private String email;
    @Column(nullable=false, unique=true, length=254) private String normalizedEmail;
    @Column(length=40) private String phone;
    @Column(nullable=false, length=80) private String industry;
    @Column(nullable=false) private Integer employeeCount;
    @Column(length=80) private String location;
    @Column(nullable=false, length=20) private String status;
    @Column(nullable=false) private Integer score;
    @Column(nullable=false, length=500) private String scoreExplanation;
    @Column(nullable=false) private LocalDateTime createdAt;
    @Column(nullable=false) private LocalDateTime updatedAt;

    @PrePersist void onCreate(){ createdAt=LocalDateTime.now(); updatedAt=createdAt; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
    public Long getId(){return id;} public String getCompanyName(){return companyName;} public void setCompanyName(String v){companyName=v;}
    public String getContactName(){return contactName;} public void setContactName(String v){contactName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getNormalizedEmail(){return normalizedEmail;} public void setNormalizedEmail(String v){normalizedEmail=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getIndustry(){return industry;} public void setIndustry(String v){industry=v;}
    public Integer getEmployeeCount(){return employeeCount;} public void setEmployeeCount(Integer v){employeeCount=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Integer getScore(){return score;} public void setScore(Integer v){score=v;}
    public String getScoreExplanation(){return scoreExplanation;} public void setScoreExplanation(String v){scoreExplanation=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
