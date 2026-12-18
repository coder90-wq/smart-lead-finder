package com.student.smartleadfinder.integration;

import com.student.smartleadfinder.dto.LeadRequest;
import com.student.smartleadfinder.dto.LeadResponse;
import com.student.smartleadfinder.repository.LeadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LeadApiIntegrationTest {
    @Autowired TestRestTemplate http;
    @Autowired LeadRepository repository;
    @BeforeEach void clean(){repository.deleteAll();}
    private HttpEntity<LeadRequest> request(String email){return new HttpEntity<>(new LeadRequest("Northstar Analytics","Maya Chen",email,null,"Software",240,"Austin, TX","New"));}

    @Test void createListFilterDuplicateAndExport(){
        ResponseEntity<LeadResponse> created=http.postForEntity("/api/leads",request("maya@example.com"),LeadResponse.class);
        assertEquals(HttpStatus.CREATED,created.getStatusCode()); assertEquals(100,created.getBody().score()); assertTrue(created.getBody().scoreExplanation().contains("Industry fit"));
        assertEquals(1,http.getForObject("/api/leads?industry=software&minScore=70",LeadResponse[].class).length);
        String duplicateCheck=http.getForObject(org.springframework.web.util.UriComponentsBuilder.fromPath("/api/leads/duplicate-check").queryParam("email","MAYA@EXAMPLE.COM").build().encode().toUri(),String.class);
        assertTrue(duplicateCheck.contains("\"duplicate\":true"),duplicateCheck);
        ResponseEntity<String> duplicate=http.postForEntity("/api/leads",request("MAYA@example.com"),String.class); assertEquals(HttpStatus.CONFLICT,duplicate.getStatusCode());
        ResponseEntity<String> csv=http.getForEntity("/api/leads/export",String.class); assertEquals(HttpStatus.OK,csv.getStatusCode()); assertTrue(csv.getBody().contains("Northstar Analytics"));
    }

    @Test void getUpdateDeleteAndDashboardStats(){
        LeadResponse created=http.postForObject("/api/leads",request("alex@example.com"),LeadResponse.class);
        assertEquals(HttpStatus.OK,http.getForEntity("/api/leads/"+created.id(),LeadResponse.class).getStatusCode());
        LeadRequest updated=new LeadRequest("Northstar Analytics","Maya Chen","alex@example.com",null,"Software",5,"Austin, TX","Contacted");
        assertEquals(HttpStatus.OK,http.exchange("/api/leads/"+created.id(),HttpMethod.PUT,new HttpEntity<>(updated),LeadResponse.class).getStatusCode());
        var stats=http.getForObject("/api/dashboard/stats",java.util.Map.class); assertEquals(1,stats.get("totalLeads"));
        assertEquals(HttpStatus.NO_CONTENT,http.exchange("/api/leads/"+created.id(),HttpMethod.DELETE,null,String.class).getStatusCode());
        assertEquals(0,http.getForObject("/api/leads",LeadResponse[].class).length);
    }
}
