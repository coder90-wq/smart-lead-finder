package com.student.smartleadfinder.config;
import com.student.smartleadfinder.entity.Lead;
import com.student.smartleadfinder.repository.LeadRepository;
import com.student.smartleadfinder.service.LeadScoringService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.util.List;
@Component @ConditionalOnProperty(name="app.seed-demo-data",havingValue="true",matchIfMissing=true)
public class DemoData implements CommandLineRunner {
    private final LeadRepository repo; private final LeadScoringService scoring;
    public DemoData(LeadRepository repo,LeadScoringService scoring){this.repo=repo;this.scoring=scoring;}
    @Override public void run(String... args){if(repo.count()>0)return; List<String[]> rows=List.of(new String[]{"Northstar Analytics","Maya Chen","maya@northstar.example","Software","240","Austin, TX","Qualified"},new String[]{"Harbor Health Group","Jordan Lee","jordan@harbor.example","Healthcare","85","Boston, MA","Contacted"},new String[]{"Atlas Freight","Sam Rivera","sam@atlas.example","Logistics","420","Chicago, IL","New"},new String[]{"Brightpath Learning","Avery Patel","avery@brightpath.example","Education","38","Denver, CO","New"},new String[]{"Copperline Finance","Taylor Kim","taylor@copperline.example","Finance","120","New York, NY","Qualified"},new String[]{"Wildwood Studio","Riley Morgan","riley@wildwood.example","Design","8","Portland, OR","Contacted"}); for(String[] r:rows){Lead l=new Lead();l.setCompanyName(r[0]);l.setContactName(r[1]);l.setEmail(r[2]);l.setNormalizedEmail(r[2].toLowerCase());l.setIndustry(r[3]);l.setEmployeeCount(Integer.valueOf(r[4]));l.setLocation(r[5]);l.setStatus(r[6]);var s=scoring.calculate(r[3],Integer.parseInt(r[4]));l.setScore(s.score());l.setScoreExplanation(s.explanation());repo.save(l);}}
}
