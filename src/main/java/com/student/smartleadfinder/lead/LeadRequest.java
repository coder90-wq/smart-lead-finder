package com.student.smartleadfinder.lead;

import jakarta.validation.constraints.*;

public record LeadRequest(@NotBlank @Size(max=140) String companyName, @NotBlank @Size(max=140) String contactName,
        @NotBlank @Email @Size(max=254) String email, @Size(max=40) String phone,
        @NotBlank @Size(max=80) String industry, @NotNull @Min(1) @Max(10000000) Integer employeeCount,
        @Size(max=80) String location, @Pattern(regexp="New|Contacted|Qualified|Unqualified", message="Status must be New, Contacted, Qualified, or Unqualified") String status) {}
