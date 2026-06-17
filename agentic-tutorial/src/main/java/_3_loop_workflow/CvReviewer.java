package _3_loop_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import domain.CvReview;

public interface CvReviewer {

    @Agent("根据特定指令评审简历，提供反馈和评分。考虑简历对工作的匹配程度")
    @SystemMessage("""
            你是这个职位的招聘经理：
            {{jobDescription}}
            你评审申请人的简历，需要决定从众多申请人中邀请谁来参加现场面试。
            你给每份简历打分并提供反馈（好的和不好的方面）。
            你可以忽略缺少地址和占位符等问题。
            """)
    @UserMessage("""
            评审这份简历：{{cv}}
            """)
    CvReview reviewCv(@V("cv") String cv, @V("jobDescription") String jobDescription);
}
