package com.student.smartleadfinder.service;

import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class LeadScoringService {
    public record Result(int score, String explanation) {}
    public Result calculate(String industry, int employees) {
        int industryPoints = switch (industry.trim().toLowerCase(Locale.ROOT)) {
            case "software", "technology", "saas", "finance", "healthcare" -> 40;
            case "manufacturing", "professional services", "logistics", "education" -> 30;
            default -> 20;
        };
        int sizePoints = employees >= 200 ? 40 : employees >= 50 ? 30 : employees >= 10 ? 20 : 10;
        int score = Math.min(100, industryPoints + sizePoints + 20);
        return new Result(score, "Industry fit " + industryPoints + "/40; team size " + sizePoints + "/40; contactability baseline 20/20.");
    }
}
