package _7_supervisor_orchestration;

import _4_parallel_workflow.HrCvReviewer;
import _4_parallel_workflow.ManagerCvReviewer;
import _4_parallel_workflow.TeamMemberCvReviewer;
import _5_conditional_workflow.EmailAssistant;
import _5_conditional_workflow.InterviewOrganizer;
import _5_conditional_workflow.OrganizingTools;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.agentic.supervisor.SupervisorContextStrategy;
import dev.langchain4j.model.chat.ChatModel;
import util.ChatModelProvider;
import util.StringLoader;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.IOException;

/**
 * 到目前为止，我们构建了确定性的工作流：
 * - 顺序、并行、条件、循环，以及它们的组合。
 * 你还可以构建监督者代理系统，其中代理将
 * 动态决定调用哪些子代理以及以何种顺序调用。
 * 在此示例中，监督者协调招聘工作流：
 * 他负责运行 HR/经理/团队评审，并要么安排
 * 面试，要么发送拒绝邮件。
 * 就像组合工作流示例的第 2 部分，但现在是"自组织"的。
 * 注意，监督者超级代理可以像其他超级代理类型一样在组合工作流中使用。
 * 重要提示：此示例使用 GPT-4o-mini 运行大约需要 50 秒。你可以在 PRETTY 日志中持续看到正在发生的事情。
 * 有加速执行的方法，请参见此文件末尾的注释。
 */
public class _7a_Supervisor_Orchestration {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 200);  // 控制从模型调用中看到的信息量
    }

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {

        // 1. 定义所有子代理
        HrCvReviewer hrReviewer = AgenticServices.agentBuilder(HrCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("hrReview")
                .build();
        // 重要的是，如果多个代理使用相同的方法名
        //（在此情况下：所有评审者都使用 'reviewCv'），我们最好命名我们的代理，如下：
        // @Agent(name = "managerReviewer", description = "根据职位描述评审简历，提供反馈和评分")

        ManagerCvReviewer managerReviewer = AgenticServices.agentBuilder(ManagerCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("managerReview")
                .build();

        TeamMemberCvReviewer teamReviewer = AgenticServices.agentBuilder(TeamMemberCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("teamMemberReview")
                .build();

        InterviewOrganizer interviewOrganizer = AgenticServices.agentBuilder(InterviewOrganizer.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools())
                .build();

        EmailAssistant emailAssistant = AgenticServices.agentBuilder(EmailAssistant.class)
                .chatModel(CHAT_MODEL)
                .tools(new OrganizingTools())
                .build();

        // 2. 构建监督者代理
        SupervisorAgent hiringSupervisor = AgenticServices.supervisorBuilder()
                .chatModel(CHAT_MODEL)
                .subAgents(hrReviewer, managerReviewer, teamReviewer, interviewOrganizer, emailAssistant)
                .contextGenerationStrategy(SupervisorContextStrategy.CHAT_MEMORY_AND_SUMMARIZATION)
                .responseStrategy(SupervisorResponseStrategy.SUMMARY) // 我们想要的是事件摘要，而不是检索单个回复
                .supervisorContext("Always use the full panel of available reviewers. Always answer in English. When invoking agent, use pure JSON (no backticks, and new lines as backslash+n).") // 监督者行为的可选上下文
                .build();
        // 重要须知：监督者将一次调用 1 个代理，然后审查其计划以选择下一个要调用的代理
        // 监督者无法并行执行代理
        // 如果代理被标记为异步，监督者将覆盖该设置（无异步执行）并发出警告

        // 3. 加载候选人简历与职位描述
        String jobDescription = StringLoader.loadFromResource("/documents/job_description_backend.txt");
        String candidateCv = StringLoader.loadFromResource("/documents/tailored_cv.txt");
        String candidateContact = StringLoader.loadFromResource("/documents/candidate_contact.txt");
        String hrRequirements = StringLoader.loadFromResource("/documents/hr_requirements.txt");
        String phoneInterviewNotes = StringLoader.loadFromResource("/documents/phone_interview_notes.txt");

        // 启动计时器
        long start = System.nanoTime();
        // 4. 使用自然语言请求调用监督者
        String result = (String) hiringSupervisor.invoke(
                "Evaluate the following candidate:\n" +
                        "Candidate CV:\n" + candidateCv + "\n\n" +
                        "Candidate Contacts:\n" + candidateContact + "\n\n" +
                        "Job Description:\n" + jobDescription + "\n\n" +
                        "HR Requirements:\n" + hrRequirements + "\n\n" +
                        "Phone Interview Notes:\n" + phoneInterviewNotes
        );
        long end = System.nanoTime();
        double elapsedSeconds = (end - start) / 1_000_000_000.0;
        // 在日志中你会注意到最后的代理 'done' 调用，这就是监督者结束调用系列的方式

        System.out.println("=== SUPERVISOR RUN COMPLETED in " + elapsedSeconds + " seconds ===");
        System.out.println(result);
    }

    // 高级用例：
    // 参见 _7b_Supervisor_Orchestration_Advanced.java 了解
    // - 类型化监督者，
    // - 上下文工程，
    // - 输出策略，
    // - 调用链观察，

    // 关于延迟：
    // 此流程的完整运行通常需要 60 秒以上。
    // 解决方案是使用 CEREBRAS 等快速推理提供商，
    // 可以在 10 秒内运行整个流程，但会犯更多错误。
    // 要使用 CEREBRAS 尝试此示例，请获取密钥（点击开始，使用免费 API 密钥）
    // https://inference-docs.cerebras.ai/quickstart
    // 并保存在环境变量中为 "CEREBRAS_API_KEY"
    // 然后将第 38 行更改为：
    // private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel("CEREBRAS");

}
