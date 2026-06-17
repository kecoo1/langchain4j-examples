package _8_non_ai_agents;

import _4_parallel_workflow.HrCvReviewer;
import _4_parallel_workflow.ManagerCvReviewer;
import _4_parallel_workflow.TeamMemberCvReviewer;
import _5_conditional_workflow.EmailAssistant;
import _5_conditional_workflow.InterviewOrganizer;
import _5_conditional_workflow.OrganizingTools;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import dev.langchain4j.agentic.supervisor.SupervisorContextStrategy;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.model.chat.ChatModel;
import domain.CvReview;
import util.ChatModelProvider;
import util.StringLoader;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Executors;

public class _8_Non_AI_Agents {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 100);  // 控制从模型调用中看到的信息量
    }

    /**
     * 这里我们展示如何在代理工作流中使用非 AI 代理（纯 Java 操作）。
     * 非 AI 代理就是方法，但可以像任何其他类型的代理一样使用。
     * 它们非常适合确定性操作，如计算、数据转换
     * 和聚合，这些场景你宁愿没有 LLM 参与。
     * 你可以外包给非 AI 代理的步骤越多，工作流就越快、越正确、越便宜。
     * 在希望对某些步骤强制执行确定性的工作流中，非 AI 代理优于工具。
     * 在此案例中，我们希望评审者的聚合分数由确定性方式计算，而不是由 LLM 计算。
     * 我们还基于聚合分数确定性地更新数据库中的申请状态。
     */

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {

        // 1. 在此包中定义 ScoreAggregator 非 AI 代理

        // 2. 为并行评审步骤构建 AI 子代理
        HrCvReviewer hrReviewer = AgenticServices.agentBuilder(HrCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("hrReview")
                .build();

        ManagerCvReviewer managerReviewer = AgenticServices.agentBuilder(ManagerCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("managerReview")
                .build();

        TeamMemberCvReviewer teamReviewer = AgenticServices.agentBuilder(TeamMemberCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("teamMemberReview")
                .build();

        // 3. 构建组合并行代理
        var executor = Executors.newFixedThreadPool(3);  // 保留引用以便稍后关闭

        UntypedAgent parallelReviewWorkflow = AgenticServices
                .parallelBuilder()
                .subAgents(hrReviewer, managerReviewer, teamReviewer)
                .executor(executor)
                .build();

        // 4. 构建包含非 AI 代理的完整工作流
        UntypedAgent collectFeedback = AgenticServices
                .sequenceBuilder()
                .subAgents(
                        parallelReviewWorkflow,
                        new ScoreAggregator(), // 非 AI 代理不需要 AgenticServices builder。outputKey 'combinedCvReview' 在类中定义
                        new StatusUpdate(), // 以 'combinedCvReview' 作为输入，无需输出
                        AgenticServices.agentAction(agenticScope -> { // 另一种添加可在 AgenticScope 上操作的非 AI 代理的方式
                            CvReview review = (CvReview) agenticScope.readState("combinedCvReview");
                            agenticScope.writeState("scoreAsPercentage", review.score * 100); // 当来自不同系统的代理通信时，通常需要输出转换
                        })
                )
                .outputKey("scoreAsPercentage") // outputKey 定义在 ScoreAggregator.java 中的非 AI 代理注解上
                .build();

        // 5. 加载输入数据
        String candidateCv = StringLoader.loadFromResource("/documents/tailored_cv.txt");
        String candidateContact = StringLoader.loadFromResource("/documents/candidate_contact.txt");
        String hrRequirements = StringLoader.loadFromResource("/documents/hr_requirements.txt");
        String phoneInterviewNotes = StringLoader.loadFromResource("/documents/phone_interview_notes.txt");
        String jobDescription = StringLoader.loadFromResource("/documents/job_description_backend.txt");

        Map<String, Object> arguments = Map.of(
                "candidateCv", candidateCv,
                "candidateContact", candidateContact,
                "hrRequirements", hrRequirements,
                "phoneInterviewNotes", phoneInterviewNotes,
                "jobDescription", jobDescription
        );

        // 6. 调用工作流
        double scoreAsPercentage = (double) collectFeedback.invoke(arguments);
        executor.shutdown();

        System.out.println("=== SCORE AS PERCENTAGE ===");
        System.out.println(scoreAsPercentage);
        // 正如我们在日志中看到的，申请状态也已相应更新

    }
}