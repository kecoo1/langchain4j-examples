package agentic._2_sequential_workflow;

import _1_basic_agent.CvGenerator;
import _2_sequential_workflow.CvTailor;
import agentic.util.GPULlama3ChatModelProvider;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;
import util.StringLoader;

import java.io.IOException;
import java.util.Map;

public class GPULlama3_2a_Sequential_Agent_Example {

    public static void main(String[] args) throws IOException {

        // 0. 从命令行参数定义 GPU 或 CPU
        if (args.length == 0) {
            System.err.println("Usage: java Main <GPU|CPU>");
            System.exit(1);
        }

        boolean useGPU = args[0].equalsIgnoreCase("GPU");

        // 1. 定义驱动代理的模型
        final ChatModel CHAT_MODEL = GPULlama3ChatModelProvider.createChatModel(useGPU);

        // 2. 定义此包中的两个子代理：
        //      - CvGenerator.java
        //      - CvTailor.java

        // 3. 使用 AgenticServices 创建两个代理
        CvGenerator cvGenerator = AgenticServices
                .agentBuilder(CvGenerator.class)
                .chatModel(CHAT_MODEL)
                .outputKey("masterCv") // 如果你想将此变量从代理1传递给代理2，
                // 则确保此处的输出键与
                // 第二个代理接口中指定的输入变量名匹配 agent_interfaces/CvTailor.java
                .build();
        CvTailor cvTailor = AgenticServices
                .agentBuilder(CvTailor.class)
                .chatModel(CHAT_MODEL) // 注意也可以使用不同的模型为不同的代理提供服务
                .outputKey("tailoredCv") // 我们需要定义输出对象的键
                // 如果我们在这里放"masterCv"，原始的master CV将被第二个代理覆盖
                // 在这种情况下我们不希望这样，但这是一个很有用的功能
                .build();

        ////////////////// 无类型示例 //////////////////////

        // 4. 构建序列
        UntypedAgent tailoredCvGenerator = AgenticServices // 除非你定义了组合代理的结果，否则使用 UntypedAgent，见下文
                .sequenceBuilder()
                .subAgents(cvGenerator, cvTailor) // 可以有任意多个，顺序很重要
                .outputKey("tailoredCv") // 这是组合代理的最终输出
                // 注意你可以使用 AgenticScope 中的任何字段作为输出
                // 例如你可以输出'masterCv'而不是tailoredCv（即使在这种情况下没有意义）
                .build();

        // 4. 从 resources/documents/ 中的文本文件加载参数
        // - user_life_story.txt
        // - job_description_backend.txt
        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");
        String instructions = "Adapt the CV to the job description below." + StringLoader.loadFromResource("/documents/job_description_backend.txt");

        // 5. 因为我们使用的是无类型代理，所以需要传递一个参数映射
        Map<String, Object> arguments = Map.of(
                "lifeStory", lifeStory, // 匹配 agent_interfaces/CvGenerator.java 中的变量名
                "instructions", instructions // 匹配 agent_interfaces/CvTailor.java 中的变量名
        );

        // 5. 调用组合代理来生成定制的简历
        long startTime = System.nanoTime();
        String tailoredCv = (String) tailoredCvGenerator.invoke(arguments);
        long endTime = System.nanoTime();

        // 6. 并打印生成的简历
        System.out.println("=== 定制简历（无类型） ===");
        System.out.println((String) tailoredCv); // 你可以观察到，如果使用 job_description_fullstack.txt 作为输入，简历会有很大不同

        // 在示例 2b 中，我们将构建相同的顺序代理，但使用类型化输出，
        // 并检查 AgenticScope

        long durationMs = (endTime - startTime) / 1_000_000;
        System.out.println("\n=== Performance ===");
        System.out.println("Inference time: " + durationMs + " ms");
    }

}
