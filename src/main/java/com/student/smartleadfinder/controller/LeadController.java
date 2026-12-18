package com.student.smartleadfinder.controller;

import jakarta.validation.Valid;
import com.student.smartleadfinder.dto.LeadRequest;
import com.student.smartleadfinder.dto.LeadResponse;
import com.student.smartleadfinder.service.LeadService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api")
public class LeadController {
    private final LeadService service;
    public LeadController(LeadService service){this.service=service;}
    @GetMapping("/leads") public List<LeadResponse> list(@RequestParam(required=false) String q,@RequestParam(required=false) String industry,@RequestParam(required=false) Integer minScore,@RequestParam(required=false) Integer maxScore){return service.list(q,industry,minScore,maxScore);}
    @GetMapping("/leads/{id}") public LeadResponse get(@PathVariable long id){return service.get(id);}
    @PostMapping("/leads") @ResponseStatus(HttpStatus.CREATED) public LeadResponse create(@Valid @RequestBody LeadRequest request){return service.create(request);}
    @PutMapping("/leads/{id}") public LeadResponse update(@PathVariable long id,@Valid @RequestBody LeadRequest request){return service.update(id,request);}
    @DeleteMapping("/leads/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable long id){service.delete(id);}
    @GetMapping("/leads/duplicate-check") public Map<String,Object> duplicate(@RequestParam String email){return service.checkDuplicate(email);}
    @GetMapping("/dashboard/stats") public Map<String,Object> stats(){return service.stats();}
    @GetMapping(value="/leads/export",produces="text/csv") public ResponseEntity<byte[]> export(@RequestParam(required=false) String q,@RequestParam(required=false) String industry,@RequestParam(required=false) Integer minScore,@RequestParam(required=false) Integer maxScore){byte[] body=service.exportCsv(service.list(q,industry,minScore,maxScore)).getBytes(StandardCharsets.UTF_8);return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=smart-leads.csv").contentType(new MediaType("text","csv",StandardCharsets.UTF_8)).body(body);}
}
