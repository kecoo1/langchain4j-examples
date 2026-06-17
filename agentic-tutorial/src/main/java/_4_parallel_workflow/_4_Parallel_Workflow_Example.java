package _4_parallel_workflow;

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
import java.util.concurrent.Executors;

public class _4_Parallel_Workflow_Example {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 300);  // 控制从模型调用中看到的信息量
    }

     /**
     * 此示例演示如何实现3个并行的 CvReviewer 智能体，它们将
     * 同时评估简历。我们将实现三个智能体：
     * - ManagerCvReviewer（判断候选人可能的工作表现）
     *      输入：简历和职位描述
     * - TeamMemberCvReviewer（判断候选人在团队中的融入程度）
     *      输入：简历
     * - HrCvReviewer（从人力资源角度检查候选人是否符合条件）
     *      输入：简历、HR 要求
     */

    // 1. 定义驱动智能体的模型
    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {

        // 2. 在此包中定义三个子智能体：
        //      - HrCvReviewer.java
        //      - ManagerCvReviewer.java
        //      - TeamMemberCvReviewer.java

        // 3. 使用 AgenticServices 创建所有智能体
        HrCvReviewer hrCvReviewer = AgenticServices.agentBuilder(HrCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("hrReview") // 每次迭代都会被覆盖，也会作为我们要观察的最终输出
                .build();

        ManagerCvReviewer managerCvReviewer = AgenticServices.agentBuilder(ManagerCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("managerReview") // 这会覆盖原始输入指令，并在每次迭代中被覆盖，用作 CvTailor 的新指令
                .build();

        TeamMemberCvReviewer teamMemberCvReviewer = AgenticServices.agentBuilder(TeamMemberCvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("teamMemberReview") // 这会覆盖原始输入指令，并在每次迭代中被覆盖，用作 CvTailor 的新指令
                .build();

        // 4. 构建序列
        var executor = Executors.newFixedThreadPool(3);  // 保留引用以便稍后关闭

        UntypedAgent cvReviewGenerator = AgenticServices // 使用 UntypedAgent，除非你定义结果组合智能体，见 _2_Sequential_Agent_Example
                .parallelBuilder()
                .subAgents(hrCvReviewer, managerCvReviewer, teamMemberCvReviewer) // 可以添加任意多个智能体
                .executor(executor) // 可选，默认使用内部缓存线程池，执行完成后自动关闭
                .outputKey("fullCvReview") // 这是我们要观察的最终输出
                .output(agenticScope -> {
                    // 从 agentic scope 中读取每个评审者的输出
                    CvReview hrReview = (CvReview) agenticScope.readState("hrReview");
                    CvReview managerReview = (CvReview) agenticScope.readState("managerReview");
                    CvReview teamMemberReview = (CvReview) agenticScope.readState("teamMemberReview");
                    // 返回带有平均评分的捆绑评审（或你想要的任何其他聚合方式）
                    String feedback = String.join("\n",
                            "HR Review: " + hrReview.feedback,
                            "Manager Review: " + managerReview.feedback,
                            "Team Member Review: " + teamMemberReview.feedback
                    );
                    double avgScore = (hrReview.score + managerReview.score + teamMemberReview.score) / 3.0;

                    return new CvReview(avgScore, feedback);
                        })
                .build();

        // 5. 从 resources/documents/ 中的文本文件加载原始参数
        String candidateCv = StringLoader.loadFromResource("/documents/tailored_cv.txt");
        String jobDescription = StringLoader.loadFromResource("/documents/job_description_backend.txt");
        String hrRequirements = StringLoader.loadFromResource("/documents/hr_requirements.txt");
        String phoneInterviewNotes = StringLoader.loadFromResource("/documents/phone_interview_notes.txt");

        // 6. 因为我们使用的是无类型智能体，所以需要传递一个参数映射
        Map<String, Object> arguments = Map.of(
                "candidateCv", candidateCv,
                "jobDescription", jobDescription
                ,"hrRequirements", hrRequirements
                ,"phoneInterviewNotes", phoneInterviewNotes
        );

        // 7. 调用组合智能体生成定制简历
        var review = cvReviewGenerator.invoke(arguments);

        // 8. 打印生成的简历
        System.out.println("=== 评审后的简历 ===");
        System.out.println(review);

        // 9. 关闭执行器
        executor.shutdown();
   }
}