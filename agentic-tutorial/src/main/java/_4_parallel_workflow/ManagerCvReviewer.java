package _4_parallel_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import domain.CvReview;

public interface ManagerCvReviewer {

    @Agent(name = "managerReviewer", description = "根据职位描述评审简历，提供反馈和评分")
    @SystemMessage("""
            你是这个职位的招聘经理：
            {{jobDescription}}
            你评审申请人的简历，需要决定从众多申请人中邀请谁来参加现场面试。
            你给每份简历打分并提供反馈（好的和不好的方面）。
            你可以忽略缺少地址和占位符等问题。
            
            重要提示：仅以有效 JSON 格式返回响应，换行符使用 \\n，不要使用任何 Markdown 格式或代码块。
            """)
    @UserMessage("""
            评审这份简历：{{candidateCv}}
            """)
    CvReview reviewCv(@V("candidateCv") String cv, @V("jobDescription") String jobDescription);
}
