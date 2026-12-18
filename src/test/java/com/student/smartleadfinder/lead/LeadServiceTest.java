package com.student.smartleadfinder.lead;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class LeadServiceTest {
 @Test void normalizesAndRejectsDuplicateEmails(){LeadRepository repository=mock(LeadRepository.class);when(repository.findByNormalizedEmail("a@example.com")).thenReturn(Optional.of(new Lead()));LeadService service=new LeadService(repository,new LeadScoringService());assertTrue((Boolean)service.checkDuplicate(" A@Example.com ").get("duplicate"));LeadRequest request=new LeadRequest("Acme","Alex","A@Example.com",null,"Software",12,null,null);assertThrows(DuplicateLeadException.class,()->service.create(request));verify(repository,never()).save(any());}
}
