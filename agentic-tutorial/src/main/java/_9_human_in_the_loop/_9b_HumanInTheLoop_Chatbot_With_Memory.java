package _9_human_in_the_loop;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.agentic.workflow.HumanInTheLoop;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import util.ChatModelProvider;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.Scanner;

public class _9b_HumanInTheLoop_Chatbot_With_Memory {

    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 300);  // 控制从模型调用中看到的信息量
    }

    /**
     * 此示例演示了一个带有"人在回路中"交互的来回循环，
     * 直到达到最终目标（退出条件），之后工作流的其余部分
     * 可以继续。
     * 循环持续直到人类确认有空，由 AiService 验证。
     * 当找不到可用时段时，循环在 5 次迭代后结束。
     */

    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) {

        // 1. 定义子代理
        MeetingProposer proposer = AgenticServices
                .agentBuilder(MeetingProposer.class)
                .chatModel(CHAT_MODEL)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(15)) // 以便代理记住已经提议过的内容
                .outputKey("proposal")
                .build();

        // 2. 添加 AiService 来判断是否已达成决策（由于任务非常简单，可以是小型本地模型）
        DecisionsReachedService decisionService = AiServices.create(DecisionsReachedService.class, CHAT_MODEL);

        // 2. 定义人在回路中的代理
        HumanInTheLoop humanInTheLoop = AgenticServices
                .humanInTheLoopBuilder()
                .description("agent that asks input from the user")
                .outputKey("candidateAnswer") // 与提议者的一个输入变量名匹配
                .responseProvider(scope -> {
                    System.out.println(scope.readState("request"));
                    System.out.print("> ");
                    try {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
                        return reader.readLine();
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to read input", e);
                    }
                })
                .async(true) // 在等待用户输入时无需阻塞整个程序
                .build();

        // 3. 构建循环
        // 这里我们只希望每次循环检查一次退出条件，而不是在每次代理调用后都检查，
        // 因此我们将两个代理捆绑到一个序列中，并将其作为一个代理提供给循环
        UntypedAgent agentSequence = AgenticServices
                .sequenceBuilder()
                .subAgents(proposer, humanInTheLoop)
                .output(agenticScope -> Map.of(
                        "proposal", agenticScope.readState("proposal"),
                        "candidateAnswer", agenticScope.readState("candidateAnswer")
                ))
                .outputKey("proposalAndAnswer")
                // 此输出包含最近的日期提议 + 候选人的回答，应该足以让后续代理安排会议（或放弃尝试）
                .build();

        UntypedAgent schedulingLoop = AgenticServices
                .loopBuilder()
                .subAgents(agentSequence)
                .exitCondition(scope -> {
                    System.out.println("--- checking exit condition ---");
                    String response = (String) scope.readState("candidateAnswer");
                    String proposal = (String) scope.readState("proposal");
                    return response != null && decisionService.isDecisionReached(proposal, response);
                })
                .outputKey("proposalAndAnswer")
                .maxIterations(5)
                .build();

        // 4. 运行调度循环
        Map<String, Object> input = Map.of("meetingTopic", "on-site visit",
                "candidateAnswer", "hi", // 此变量需要预先存在于 AgenticScope 中，因为 MeetingProposer 将其作为输入
                "memoryId", "user-1234"); // 如果不设置 memoryId，提议者代理将不会记住他已经提议过的内容

        var lastProposalAndAnswer = schedulingLoop.invoke(input);

        System.out.println("=== Result: last proposalAndAnswer ===");
        System.out.println(lastProposalAndAnswer);
    }
}
