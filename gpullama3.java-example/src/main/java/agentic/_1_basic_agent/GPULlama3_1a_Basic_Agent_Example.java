package agentic._1_basic_agent;

import _1_basic_agent.CvGenerator;
import agentic.util.GPULlama3ChatModelProvider;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import util.StringLoader;

import java.io.IOException;

/**
 * 演示如何将 GPULlama3 作为 agentic-tutorial 中 _1a_Basic_Agent_Example 的模型提供者部署。
 *
 * 此改编版将标准的 ChatModelProvider 替换为 GPULlama3ChatModelProvider，
 * 为简历生成代理启用本地 GPU 加速或基于 CPU 的推理。
 * 该示例保持相同的代理行为和工作流程，同时展示如何集成本地 LLM 模型而非基于云的服务商。
 *
 * 与原始教程示例的主要区别：
 * - 使用 GPULlama3ChatModelProvider 替代 ChatModelProvider
 * - 需要命令行参数（GPU/CPU）以选择硬件加速
 * - 包含性能基准测试以测量本地推理时间
 * - 需要 LOCAL_LLMS_PATH 环境变量以指定模型文件位置
 *
 * 用法：使用 "GPU" 或 "CPU" 作为命令行参数运行。
 */

public class GPULlama3_1a_Basic_Agent_Example {

    public static void main(String[] args) throws IOException {

        // 0. 从命令行参数定义 GPU 或 CPU
        if (args.length == 0) {
            System.err.println("Usage: java Main <GPU|CPU>");
            System.exit(1);
        }

        boolean useGPU = args[0].equalsIgnoreCase("GPU");

        // 1. 定义驱动代理的模型
        final ChatModel CHAT_MODEL = GPULlama3ChatModelProvider.createChatModel(useGPU);

        // 2. 在 agent_interfaces/CvGenerator.java 中定义代理行为

        // 3. 使用 AgenticServices 创建代理
        CvGenerator cvGenerator = AgenticServices
                .agentBuilder(CvGenerator.class)
                .chatModel(CHAT_MODEL)
                .outputKey("masterCv") // 我们可以选择性地定义输出对象的键
                .build();

        // 4. 从 resources/documents/user_life_story.txt 加载文本文件
        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");

        // 5. 调用代理生成简历
        long startTime = System.nanoTime();
        String cv = cvGenerator.generateCv(lifeStory);
        long endTime = System.nanoTime();


        // 6. 打印生成的简历
        System.out.println("=== CV ===");
        System.out.println(cv);

        // 在示例 1b 中，我们将构建相同的代理但使用结构化输出

        long durationMs = (endTime - startTime) / 1_000_000; // 转换为毫秒
        System.out.println("\n=== Performance ===");
        System.out.println("Inference time: " + durationMs + " ms");

    }
}
