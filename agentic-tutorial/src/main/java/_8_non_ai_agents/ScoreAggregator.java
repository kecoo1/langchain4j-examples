package _8_non_ai_agents;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;
import domain.CvReview;

/**
 * 非 AI 代理，用于聚合多个简历评审为综合评审。
 * 这展示了普通 Java 操作如何可以作为一等代理使用
 * 在代理工作流中，使它们与 AI 驱动的代理可互换。
 */
public class ScoreAggregator {

    @Agent(description = "Aggregates HR/Manager/Team reviews into a combined review", outputKey = "combinedCvReview")
    public CvReview aggregate(@V("hrReview") CvReview hr,
                             @V("managerReview") CvReview mgr,
                             @V("teamMemberReview") CvReview team) {

        System.out.println("ScoreAggregator called with hrReview: " + hr +
                ", managerReview: " + mgr +
                ", teamMemberReview: " + team);

        double avgScore = (hr.score + mgr.score + team.score) / 3.0;
        
        String combinedFeedback = String.join("\n\n",
                "HR Review: " + hr.feedback,
                "Manager Review: " + mgr.feedback,
                "Team Member Review: " + team.feedback
        );
        
        return new CvReview(avgScore, combinedFeedback);
    }
}

