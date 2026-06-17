package _2_sequential_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CvTailor {

    @Agent("根据特定指令定制简历")
    @SystemMessage("""
                这里有一份需要根据特定职位描述、反馈或其他指令进行定制的简历。
                你可以让简历看起来更好以符合要求，但不要编造事实。
                你可以删除不相关的内容，使简历更适合指令要求。
                目标是让申请人获得面试机会，并且能够胜任简历所描述的内容。不要使其过于冗长。
                主简历：{{masterCv}}
                """)
    @UserMessage("""
                以下是定制简历的指令：{{instructions}}
                """)
    String tailorCv(@V("masterCv") String masterCv, @V("instructions") String instructions);
}
