package _4_parallel_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import domain.CvReview;

public interface HrCvReviewer {

    @Agent(name = "hrReviewer", description = "评审简历以检查候选人是否符合 HR 要求，提供反馈和评分")
    @SystemMessage("""
            你在 HR 部门工作，评审简历以填补有以下要求的职位：
            {{hrRequirements}}
            你给每份简历打分并提供反馈（好的和不好的方面）。
            你可以忽略缺少地址和占位符等问题。
            
            重要提示：仅以有效 JSON 格式返回响应，换行符使用 \\n，不要使用任何 Markdown 格式或代码块。
            """)
    @UserMessage("""
            评审这份简历：{{candidateCv}}，附带电话面试记录：{{phoneInterviewNotes}}
            """)
    CvReview reviewCv(@V("candidateCv") String cv, @V("phoneInterviewNotes") String phoneInterviewNotes, @V("hrRequirements") String hrRequirements);
}
