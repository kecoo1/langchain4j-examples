package agentic._1_basic_agent;

import _1_basic_agent.CvGeneratorStructuredOutput;
import agentic.util.GPULlama3ChatModelProvider;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import domain.Cv;
import util.StringLoader;

import java.io.IOException;

/**
 * 演示如何将 GPULlama3 作为 agentic-tutorial 中 _1b_Basic_Agent_Example_Structured 的模型提供者部署。
 *
 * 此改编版将标准的 ChatModelProvider 替换为 GPULlama3ChatModelProvider，
 * 为生成结构化简历输出启用本地 GPU 加速或基于 CPU 的推理。
 * 与返回纯文本的示例 1a 不同，此示例生成结构化的 Cv Java 对象，
 * 展示了 GPULlama3 通过本地 LLM 推理生成结构化数据的能力。
 *
 * 与原始教程示例的主要区别：
 * - 使用 GPULlama3ChatModelProvider 替代 ChatModelProvider
 * - 需要命令行参数（GPU/CPU）以选择硬件加速
 * - 包含对不兼容的 LLM 生成输出的异常处理
 * - 包含性能基准测试以测量本地推理时间
 * - 需要 LOCAL_LLMS_PATH 环境变量以指定模型文件位置
 *
 * 用法：使用 "GPU" 或 "CPU" 作为命令行参数运行。
 */
public class GPULlama3_1b_Basic_Agent_Example_Structured {

    public static void main(String[] args) throws IOException {

        // 0. 从命令行参数定义 GPU 或 CPU
        if (args.length == 0) {
            System.err.println("Usage: java Main <GPU|CPU>");
            System.exit(1);
        }

        boolean useGPU = args[0].equalsIgnoreCase("GPU");

        // 1. 定义驱动代理的模型
        final ChatModel CHAT_MODEL = GPULlama3ChatModelProvider.createChatModel(useGPU);

        // 2. 在 agent_interfaces/CvGeneratorStructuredOutput.java 中定义代理行为

        // 3. 使用 AgenticServices 创建代理
        CvGeneratorStructuredOutput cvGeneratorStructuredOutput = AgenticServices
                .agentBuilder(CvGeneratorStructuredOutput.class)
                .chatModel(CHAT_MODEL)
                .build();

        // 4. 从 resources/documents/user_life_story.txt 加载文本文件
        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");

        // 5. 从代理获取 Cv 对象
        long startTime = System.nanoTime();
        long endTime;
        try {
            Cv cvStructured = cvGeneratorStructuredOutput.generateCv(lifeStory);
            endTime = System.nanoTime();

            System.out.println("\n\n=== CV OBJECT ===");
            System.out.println(cvStructured);

        } catch (Exception e) {
            endTime = System.nanoTime(); // 仍然测量推理时间
            e.printStackTrace();
            System.out.println("\n\n=== CV OBJECT ===");
            System.out.println("Incompatible LLM-generated output. Cv object not created.");
        }

        long durationMs = (endTime - startTime) / 1_000_000;
        System.out.println("\n=== Performance ===");
        System.out.println("Inference time: " + durationMs + " ms");
    }

}
