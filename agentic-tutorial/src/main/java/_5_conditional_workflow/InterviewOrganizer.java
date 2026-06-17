package _5_conditional_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface InterviewOrganizer {

    @Agent("组织与申请人的现场面试")
    @SystemMessage("""
            你通过向所有相关员工发送日历邀请来组织现场会议，
            安排在当前日期起一周后的上午进行3小时的面试。
            这是相关的职位空缺：{{jobDescription}}
            你还会向候选人发送祝贺邮件，包含面试详情
            以及他来现场之前需要了解的所有事项。
            最后，你将申请状态更新为 'invited on-site'（已邀请现场面试）。
            """)
    @UserMessage("""
            与此候选人组织一次现场面试会议（适用外部访客政策）：{{candidateContact}}
            """)
    String organize(@V("candidateContact") String candidateContact, @V("jobDescription") String jobDescription);
}
