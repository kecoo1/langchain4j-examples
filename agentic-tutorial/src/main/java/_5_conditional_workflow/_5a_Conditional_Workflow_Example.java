package _5_conditional_workflow;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import domain.CvReview;
import util.ChatModelProvider;
import util.StringLoader;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.IOException;
import java.util.Map;

public class _5a_Conditional_Workflow_Example {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 200);  // 控制从模型调用中看到的信息量
    }

    /**
     * 此示例演示条件智能体工作流。
     * 根据评分和候选人资料，我们将要么
     * - 调用一个为候选人准备现场面试的智能体
     * - 调用一个发送婉拒邮件的智能体
     */

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {

        // 2. 在此包中定义两个子智能体：
        //      - EmailAssistant.java
        //      - InterviewOrganizer.java

        // 3. 使用 AgenticServices 创建所有智能体
        EmailAssistant emailAssistant = AgenticServices.agentBuilder(EmailAssistant.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools()) // 智能体可以使用其中定义的所有工具
                .build();
        InterviewOrganizer interviewOrganizer = AgenticServices.agentBuilder(InterviewOrganizer.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools())
                .contentRetriever(RagProvider.loadHouseRulesRetriever()) // 这是如何为智能体添加 RAG 的方式
                .build();

        // 4. 构建条件工作流
        UntypedAgent candidateResponder = AgenticServices // 使用 UntypedAgent，除非你定义结果组合智能体，见 _2_Sequential_Agent_Example
                .conditionalBuilder()
                .subAgents(agenticScope -> ((CvReview) agenticScope.readState("cvReview")).score >= 0.8, interviewOrganizer)
                .subAgents(agenticScope -> ((CvReview) agenticScope.readState("cvReview")).score < 0.8, emailAssistant)
                .build();
        // 温馨提示：当定义了多个条件时，它们会按顺序依次执行。
        // 如果你想在此处并行执行，请使用异步智能体，如 _5b_Conditional_Workflow_Example_Async 所示

        // 5. 从 resources/documents/ 中的文本文件加载参数
        String candidateCv = StringLoader.loadFromResource("/documents/tailored_cv.txt");
        String candidateContact = StringLoader.loadFromResource("/documents/candidate_contact.txt");
        String jobDescription = StringLoader.loadFromResource("/documents/job_description_backend.txt");
        CvReview cvReviewFail = new CvReview(0.6, "The CV is good but lacks some technical details relevant for the backend position.");
        CvReview cvReviewPass = new CvReview(0.9, "The CV is excellent and matches all requirements for the backend position.");

        // 5. 因为我们使用的是无类型智能体，所以需要传递所有输入参数的映射
        Map<String, Object> arguments = Map.of(
                "candidateCv", candidateCv,
                "candidateContact", candidateContact,
                "jobDescription", jobDescription,
                "cvReview", cvReviewPass // 改为 cvReviewFail 以查看另一个分支
        );

        // 5. 调用条件智能体，根据评审结果回复候选人
        candidateResponder.invoke(arguments);
        // 在此示例中，我们没有对 AgenticScope 做有意义的更改
        // 也没有有意义的输出可打印，因为工具执行了最终操作。
        // 我们向控制台打印工具执行的操作（已发送邮件、已更新申请状态）

        // 当你在调试模式下观察日志时，工具调用结果 'success' 仍会发送给模型
        // 并且模型仍然会回答类似 "The email has been sent to John Doe informing him ..." 的内容

        // 参考信息：如果工具是你的最后操作且你不想之后回调模型，
        // 你通常会添加 @Tool(returnBehavior = ReturnBehavior.IMMEDIATE)`
        // https://docs.langchain4j.dev/tutorials/tools#returning-immediately-the-result-of-a-tool-execution-request
        // !!! 但在智能体工作流中，不建议对工具使用立即返回行为，
        // 因为立即返回行为会将工具结果存储在 AgenticScope 中，可能导致问题

        // 参考信息：这是一个在条件上进行代码检查的路由行为示例。
        // 路由行为也可以通过让 LLM 决定接下来使用哪个/哪些最优工具/智能体来实现，
        // 可以使用：
        // - 监督智能体 (Supervisor agent)：对智能体进行操作，见 _7_supervisor_orchestration
        // - 将 AiServices 作为工具使用，如下所示
        // RouterService routerService = AiServices.builder(RouterAgent.class)
        //        .chatModel(model)
        //        .tools(medicalExpert, legalExpert, technicalExpert)
        //        .build();
        //
        // 最佳方案取决于你的使用场景：
        //
        // - 使用条件智能体，你可以硬编码调用条件
        // - 而使用 AiServices 或监督智能体，LLM 决定调用哪个专家
        //
        // - 使用智能体方案（条件、监督），所有中间状态和调用链都存储在 AgenticScope 中
        // - 而使用 AiServices，跟踪调用链或中间状态要困难得多

    }
}