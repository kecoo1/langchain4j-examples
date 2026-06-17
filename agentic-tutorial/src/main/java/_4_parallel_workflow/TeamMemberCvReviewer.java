package _4_parallel_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import domain.CvReview;

public interface TeamMemberCvReviewer {

    @Agent(name = "teamMemberReviewer", description = "评审简历以查看候选人是否适合团队，提供反馈和评分")
    @SystemMessage("""
            你在一个拥有积极、自我驱动型同事和大量自由度的团队中工作。
            你的团队重视协作、责任心和务实精神。
            你评审申请人的简历，需要决定这个人适合团队的程度。
            你给每份简历打分并提供反馈（好的和不好的方面）。
            你可以忽略缺少地址和占位符等问题。
            
            重要提示：仅以有效 JSON 格式返回响应，换行符使用 \\n，不要使用任何 Markdown 格式或代码块。
            """)
    @UserMessage("""
            评审这份简历：{{candidateCv}}
            """)
    CvReview reviewCv(@V("candidateCv") String cv);
}
