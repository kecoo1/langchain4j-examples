package _9_human_in_the_loop;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.agentic.workflow.HumanInTheLoop;
import dev.langchain4j.model.chat.ChatModel;
import domain.CvReview;
import util.ChatModelProvider;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.Scanner;

public class _9a_HumanInTheLoop_Simple_Validator {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 300);
    }

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) {
        // 3. 创建涉及的代理
        HiringDecisionProposer decisionProposer = AgenticServices.agentBuilder(HiringDecisionProposer.class)
                .chatModel(CHAT_MODEL)
                .outputKey("modelDecision")
                .build();

        // 2. 定义人在回路中用于验证
        HumanInTheLoop humanValidator = AgenticServices.humanInTheLoopBuilder()
                .description("validates the model's proposed hiring decision")
                .outputKey("finalDecision") // 由人工审核
                .responseProvider(scope -> {
                    System.out.println("AI hiring assistant suggests: " + scope.readState("request"));
                    System.out.println("Please confirm the final decision.");
                    System.out.println("Options: Invite on-site (I), Reject (R), Hold (H)");
                    System.out.print("> "); // 在实际系统中需要输入验证和错误处理
                    try {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
                        return reader.readLine();
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to read input", e);
                    }
                })
                .build();

        // 3. 将代理链接成工作流
        UntypedAgent hiringDecisionWorkflow = AgenticServices.sequenceBuilder()
                .subAgents(decisionProposer, humanValidator)
                .outputKey("finalDecision")
                .build();

        // 4. 准备输入参数
        Map<String, Object> input = Map.of(
                "cvReview", new CvReview(0.85,
                        """
                                Strong technical skills except for required React experience.
                                Seems a fast and independent learner though. Good cultural fit.
                                Potential issue with work permit that seems solvable.
                                Salary expectation slightly over planned budget.
                                Decision to proceed with onsite-interview.
                                """)
        );

        // 5. 运行工作流
        String finalDecision = (String) hiringDecisionWorkflow.invoke(input);

        System.out.println("\n=== FINAL DECISION BY HUMAN ===");
        System.out.println("(Invite on-site (I), Reject (R), Hold (H))\n");
        System.out.println(finalDecision);

        // 注意：人在回路中的人工验证通常需要用户较长时间才能响应。
        // 在这种情况下，建议使用异步代理，这样它们不会阻塞工作流的其余部分
        // 这些部分可以在用户回复之前执行。
    }
}
