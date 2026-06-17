package _8_non_ai_agents;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;
import domain.CvReview;

/**
 * 非 AI 代理，根据分数更新申请状态。
 * 这展示了普通 Java 操作如何可以作为一等代理使用
 * 在代理工作流中，使它们与 AI 驱动的代理可互换。
 */
public class StatusUpdate {

    @Agent(description = "Update application status based on score")
    public void update(@V("combinedCvReview") CvReview aggregateCvReview) {
        double score = aggregateCvReview.score;
        System.out.println("StatusUpdate called with score: " + score);

        if (score >= 8.0) {
            // 模拟数据库更新
            System.out.println("Application status updated to: INVITED");
        } else {
            // 模拟数据库更新
            System.out.println("Application status updated to: REJECTED");
        }
    }
}

