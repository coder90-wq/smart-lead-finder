package com.student.smartleadfinder.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class LeadScoringServiceTest {
 private final LeadScoringService scoring=new LeadScoringService();
 @Test void rewardsIndustryAndLargerTeams(){assertEquals(100,scoring.calculate("Software",250).score());assertEquals(80,scoring.calculate("Healthcare",20).score());}
 @Test void explainsScoreAndCapsAtOneHundred(){var result=scoring.calculate("Unknown",1);assertEquals(50,result.score());assertTrue(result.explanation().contains("Industry fit 20/40"));}
}
