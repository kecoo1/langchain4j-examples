package _5_conditional_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface EmailAssistant {

    @Agent("向未通过的候选人发送拒绝邮件，返回发送的邮件 ID，如果无法发送则返回 0")
    @SystemMessage("""
            你向未通过第一轮评审的申请人发送一封礼貌的邮件。
            你还会将申请状态更新为 'rejected'（已拒绝）。
            你返回发送的邮件 ID。
            """)
    @UserMessage("""
            被拒绝的候选人：{{candidateContact}}
            
            对应职位：{{jobDescription}}
            """)
    int send(@V("candidateContact") String candidateContact, @V("jobDescription") String jobDescription);
}
