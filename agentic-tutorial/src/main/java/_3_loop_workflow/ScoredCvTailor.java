package _3_loop_workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import domain.CvReview;

public interface ScoredCvTailor {

    @Agent("根据特定指令定制简历")
    @SystemMessage("""
            这里有一份需要根据特定职位描述、反馈或其他指令进行定制的简历。
            你可以让简历看起来更好以符合要求，但不要编造事实。
            你可以删除不相关的内容，使简历更适合指令要求。
            目标是让申请人获得面试机会，并且能够胜任简历所描述的内容。
            当前简历：{{cv}}
            """)
    @UserMessage("""
            以下是定制简历的指令和反馈：
            （同样，不要编造原始简历中不存在的事实。
            如果申请人不合适，突出他现有最匹配的特征，
            但不要捏造事实）
            评审意见：{{cvReview}}
            """)
    String tailorCv(@V("cv") String cv, @V("cvReview") CvReview cvReview);
}
