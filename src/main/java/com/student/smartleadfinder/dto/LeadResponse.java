package com.student.smartleadfinder.dto;

import com.student.smartleadfinder.entity.Lead;

import java.time.LocalDateTime;

public record LeadResponse(Long id, String companyName, String contactName, String email, String phone, String industry,
        Integer employeeCount, String location, String status, Integer score, String scoreExplanation,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static LeadResponse from(Lead l){return new LeadResponse(l.getId(),l.getCompanyName(),l.getContactName(),l.getEmail(),l.getPhone(),l.getIndustry(),l.getEmployeeCount(),l.getLocation(),l.getStatus(),l.getScore(),l.getScoreExplanation(),l.getCreatedAt(),l.getUpdatedAt());}
}
