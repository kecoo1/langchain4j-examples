package _3_loop_workflow;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import domain.CvReview;
import util.ChatModelProvider;
import util.StringLoader;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class _3b_Loop_Agent_Example_States_And_Fail {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 300);  // 控制从模型调用中看到的信息量
    }

    /**
     * 这里我们构建与 3a 中相同的循环智能体，但这次我们应该看到它失败，
     * 通过试图将简历定制到不匹配的职位描述。
     * 我们还将返回最新的评分和反馈，以及最终的简历，
     * 这样我们可以检查是否获得了良好的评分以及是否值得提交这份简历。
     * 我们还展示了一个技巧来检查评审的中间状态（每次循环都会被覆盖）
     * 通过在每次检查退出条件时（即每次智能体调用后）将它们存储在列表中。
     */

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {

        // 1. 创建所有子智能体（与之前相同）
        CvReviewer cvReviewer = AgenticServices.agentBuilder(CvReviewer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("cvReview") // 每次迭代都会更新，为下一次定制提供新的反馈
                .build();
        ScoredCvTailor scoredCvTailor = AgenticServices.agentBuilder(ScoredCvTailor.class)
                .chatModel(CHAT_MODEL)
                .outputKey("cv") // 每次迭代都会更新，持续改进简历
                .build();

        // 2. 构建序列并在每次检查退出条件时存储评审
        // 知道是满足了退出条件还是达到了最大迭代次数可能很重要
        // （例如，John 可能根本不想申请这份工作）。
        // 你可以更改输出变量，使其包含最后的评分和反馈，并在循环结束后自行检查。
        // 你也可以将中间值存储在可变列表中供以后检查。
        // 下面的代码同时做了这两件事。
        List<CvReview> reviewHistory = new ArrayList<>();

        UntypedAgent reviewedCvGenerator = AgenticServices // 使用 UntypedAgent，除非你定义结果组合智能体，见下方说明
                .loopBuilder().subAgents(cvReviewer, scoredCvTailor) // 可以添加任意多个智能体，顺序很重要
                .outputKey("cvAndReview") // 这是我们要观察的最终输出
                .output(agenticScope -> {
                    Map<String, Object> cvAndReview = Map.of(
                            "cv", agenticScope.readState("cv"),
                            "finalReview", agenticScope.readState("cvReview")
                    );
                    return cvAndReview;
                })
                .exitCondition(scope -> {
                    CvReview review = (CvReview) scope.readState("cvReview");
                    reviewHistory.add(review); // 捕获每次智能体调用时的评分+反馈
                    System.out.println("退出检查，评分=" + review.score);
                    return review.score >= 0.8;
                })
                .maxIterations(3) // 安全机制，避免无限循环，以防退出条件始终不满足
                .build();

        // 3. 从 resources/documents/ 中的文本文件加载原始参数
        // - master_cv.txt
        // - job_description_backend.txt
        String masterCv = StringLoader.loadFromResource("/documents/master_cv.txt");
        String fluteJobDescription = "We are looking for a passionate flute teacher to join our music academy.";

        // 4. 因为我们使用的是无类型智能体，所以需要传递一个参数映射
        Map<String, Object> arguments = Map.of(
                "cv", masterCv, // 从主简历开始，它将不断改进
                "jobDescription", fluteJobDescription
        );

        // 5. 调用组合智能体生成定制简历
        Map<String, Object> cvAndReview = (Map<String, Object>) reviewedCvGenerator.invoke(arguments);

        // 你可以在日志中观察步骤，例如：
        // 第1轮输出："content": "{\n  \"score\": 0.0,\n  \"feedback\": \"This CV is not suitable for the flute teacher position at our music academy...
        // 第2轮输出："content": "{\n  \"score\": 0.3,\n  \"feedback\": \"John's CV demonstrates strong soft skills such as communication, patience, and adaptability, which are important in a teaching role. However, the absence of formal music training or ...
        // 第3轮输出："content": "{\n  \"score\": 0.4,\n  \"feedback\": \"John Doe demonstrates strong soft skills and mentoring experience,...

        System.out.println("=== 为长笛老师定制的评审后简历 ===");
        System.out.println(cvAndReview.get("cv")); // 循环后的最终简历

        // 现在你在输出映射中得到 finalReview，这样你可以检查
        // 最终的评分和反馈是否满足你的要求
        CvReview review = (CvReview) cvAndReview.get("finalReview");
        System.out.println("=== 长笛老师的最终评审 ===");
        System.out.println("CV" + (review.score >= 0.8 ? " passes" : " does not pass") + " with score=" + review.score);
        System.out.println("Final feedback: " + review.feedback);

        // 在 reviewHistory 中你可以找到完整的评审历史
        System.out.println("=== 长笛老师的完整评审历史 ===");
        System.out.println(reviewHistory);

    }
}
