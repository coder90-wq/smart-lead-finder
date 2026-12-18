package com.student.smartleadfinder.service;

import com.student.smartleadfinder.dto.LeadRequest;
import com.student.smartleadfinder.dto.LeadResponse;
import com.student.smartleadfinder.entity.Lead;
import com.student.smartleadfinder.exception.DuplicateLeadException;
import com.student.smartleadfinder.repository.LeadRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class LeadService {
    private final LeadRepository repository;
    private final LeadScoringService scoring;
    public LeadService(LeadRepository repository, LeadScoringService scoring){this.repository=repository;this.scoring=scoring;}

    public List<LeadResponse> list(String q, String industry, Integer minScore, Integer maxScore) {
        Specification<Lead> spec = (root, query, cb) -> cb.conjunction();
        if(q!=null&&!q.isBlank()) spec=spec.and((root,query,cb)->cb.like(cb.lower(root.get("companyName")), "%"+q.trim().toLowerCase(Locale.ROOT)+"%"));
        if(industry!=null&&!industry.isBlank()) spec=spec.and((root,query,cb)->cb.equal(cb.lower(root.get("industry")),industry.trim().toLowerCase(Locale.ROOT)));
        if(minScore!=null) spec=spec.and((root,query,cb)->cb.greaterThanOrEqualTo(root.get("score"),minScore));
        if(maxScore!=null) spec=spec.and((root,query,cb)->cb.lessThanOrEqualTo(root.get("score"),maxScore));
        return repository.findAll(spec, Sort.by(Sort.Direction.DESC,"score").and(Sort.by("companyName"))).stream().map(LeadResponse::from).toList();
    }
    public LeadResponse get(long id){return LeadResponse.from(find(id));}
    @Transactional public LeadResponse create(LeadRequest request){
        String normalized=normalize(request.email());
        if(repository.findByNormalizedEmail(normalized).isPresent()) throw new DuplicateLeadException(normalized);
        Lead lead=new Lead(); apply(lead,request); lead.setNormalizedEmail(normalized); return LeadResponse.from(repository.save(lead));
    }
    @Transactional public LeadResponse update(long id,LeadRequest request){
        Lead lead=find(id); String normalized=normalize(request.email());
        if(repository.existsByNormalizedEmailAndIdNot(normalized,id)) throw new DuplicateLeadException(normalized);
        apply(lead,request); lead.setNormalizedEmail(normalized); return LeadResponse.from(repository.save(lead));
    }
    public void delete(long id){repository.delete(find(id));}
    public Map<String,Object> checkDuplicate(String email){String normalized=normalize(email); Optional<Lead> existing=repository.findByNormalizedEmail(normalized); return existing.<Map<String,Object>>map(l->Map.of("duplicate",true,"normalizedEmail",normalized,"lead",LeadResponse.from(l))).orElseGet(()->Map.of("duplicate",false,"normalizedEmail",normalized));}
    public Map<String,Object> stats(){List<Lead> all=repository.findAll(); double avg=all.stream().mapToInt(Lead::getScore).average().orElse(0); long high=all.stream().filter(l->l.getScore()>=70).count(); return Map.of("totalLeads",all.size(),"highQualityLeads",high,"duplicateLeads",0,"averageScore",Math.round(avg*10.0)/10.0);}
    public String exportCsv(List<LeadResponse> leads){StringBuilder out=new StringBuilder("id,companyName,contactName,email,phone,industry,employeeCount,location,status,score,scoreExplanation\r\n"); for(LeadResponse l:leads){ Object[] values={l.id(),l.companyName(),l.contactName(),l.email(),l.phone(),l.industry(),l.employeeCount(),l.location(),l.status(),l.score(),l.scoreExplanation()}; for(int i=0;i<values.length;i++){if(i>0)out.append(',');out.append(csv(values[i]==null?"":values[i].toString()));}out.append("\r\n");}return out.toString();}
    public static String normalize(String email){return email==null?"":email.trim().toLowerCase(Locale.ROOT);}
    private Lead find(long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Lead not found"));}
    private void apply(Lead l,LeadRequest r){l.setCompanyName(r.companyName().trim());l.setContactName(r.contactName().trim());l.setEmail(r.email().trim());l.setPhone(clean(r.phone()));l.setIndustry(r.industry().trim());l.setEmployeeCount(r.employeeCount());l.setLocation(clean(r.location()));l.setStatus(r.status()==null||r.status().isBlank()?"New":r.status());var result=scoring.calculate(r.industry(),r.employeeCount());l.setScore(result.score());l.setScoreExplanation(result.explanation());}
    private String clean(String s){return s==null||s.isBlank()?null:s.trim();}
    private String csv(String value){return "\""+value.replace("\"","\"\"")+"\"";}
}
