package _7_supervisor_orchestration;

import _4_parallel_workflow.HrCvReviewer;
import _4_parallel_workflow.ManagerCvReviewer;
import _4_parallel_workflow.TeamMemberCvReviewer;
import _5_conditional_workflow.EmailAssistant;
import _5_conditional_workflow.InterviewOrganizer;
import _5_conditional_workflow.OrganizingTools;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.scope.ResultWithAgenticScope;
import dev.langchain4j.agentic.supervisor.SupervisorContextStrategy;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.model.chat.ChatModel;
import util.ChatModelProvider;
import util.StringLoader;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 高级监督者示例，使用显式 AgenticScope 检查演变的上下文
 */
public class _7b_Supervisor_Orchestration_Advanced {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 200);
    }

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    /**
     * 在此示例中，我们构建一个类似于 _7a_Supervisor_Orchestration 的监督者，
     * 但探索监督者的一些额外功能：
     * - 类型化监督者，
     * - 上下文工程，
     * - 输出策略，
     * - 调用链观察，
     * - 上下文演变检查
     */
    public static void main(String[] args) throws IOException {

        // 1. 定义子代理
        HrCvReviewer hrReviewer = AgenticServices.agentBuilder(HrCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .build();
        ManagerCvReviewer managerReviewer = AgenticServices.agentBuilder(ManagerCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .build();
        TeamMemberCvReviewer teamReviewer = AgenticServices.agentBuilder(TeamMemberCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .build();
        InterviewOrganizer interviewOrganizer = AgenticServices.agentBuilder(InterviewOrganizer.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools())
                .outputKey("response")
                .build();
        EmailAssistant emailAssistant = AgenticServices.agentBuilder(EmailAssistant.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools())
                .outputKey("response")
                .build();

        // 2. 构建监督者

        HiringSupervisor hiringSupervisor = AgenticServices
                .supervisorBuilder(HiringSupervisor.class)
                .chatModel(CHAT_MODEL)
                .subAgents(hrReviewer, managerReviewer, teamReviewer, interviewOrganizer, emailAssistant)
                .contextGenerationStrategy(SupervisorContextStrategy.CHAT_MEMORY_AND_SUMMARIZATION)
                // 根据监督者需要了解子代理正在做什么，
                // 你可以选择 contextGenerationStrategy CHAT_MEMORY、SUMMARIZATION 或 CHAT_MEMORY_AND_SUMMARIZATION
                .responseStrategy(SupervisorResponseStrategy.SCORED) // 此策略使用评分模型来决定最近响应或摘要哪个最能解决用户请求
                // 此处的输出函数将覆盖响应策略
                .supervisorContext("Policy: Always check HR first, escalate if needed, reject low-fit.")
                .build();

        // 3. 加载输入数据
        String jobDescription = StringLoader.loadFromResource("/documents/job_description_backend.txt");
        String candidateCv = StringLoader.loadFromResource("/documents/tailored_cv.txt");
        String candidateContact = StringLoader.loadFromResource("/documents/candidate_contact.txt");
        String hrRequirements = StringLoader.loadFromResource("/documents/hr_requirements.txt");
        String phoneInterviewNotes = StringLoader.loadFromResource("/documents/phone_interview_notes.txt");

        String request = "Evaluate this candidate and either schedule an interview or send a rejection email.\n"
                + "Candidate CV:\n" + candidateCv + "\n"
                + "Candidate Contacts:\n" + candidateContact + "\n"
                + "Job Description:\n" + jobDescription + "\n"
                + "HR Requirements:\n" + hrRequirements + "\n"
                + "Phone Interview Notes:\n" + phoneInterviewNotes;

        // 4. 调用监督者
        long start = System.nanoTime();
        ResultWithAgenticScope<String> decision = hiringSupervisor.invoke(request, "Manager technical review is most important.");
        long end = System.nanoTime();

        System.out.println("=== Hiring Supervisor finished in " + ((end - start) / 1_000_000_000.0) + "s ===");
        System.out.println(decision.result());

        // 打印收集的上下文
        System.out.println("\n=== Context as Conversation ===");
        System.out.println(decision.agenticScope().contextAsConversation()); // 将在下一个版本中生效

    }
}
