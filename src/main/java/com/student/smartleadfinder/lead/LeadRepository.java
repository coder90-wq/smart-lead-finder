package com.student.smartleadfinder.lead;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface LeadRepository extends JpaRepository<Lead,Long>, JpaSpecificationExecutor<Lead> {
    Optional<Lead> findByNormalizedEmail(String email);
    boolean existsByNormalizedEmailAndIdNot(String email, Long id);
}
