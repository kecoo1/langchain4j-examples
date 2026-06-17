package _1_basic_agent;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import util.ChatModelProvider;
import util.StringLoader;
import util.log.CustomLogging;
import util.log.LogLevels;

import java.io.IOException;

public class _1a_Basic_Agent_Example {

    /**
     * 此示例演示如何实现一个基础智能体，以展示基本语法。
     * 请注意，智能体只有在与其他智能体组合时才真正有用，我们将在后续步骤中展示。
     * 如果只有一个智能体，最好使用 AiService。
     *
     * 这个基础智能体将用户的人生经历转化为一份清晰完整的简历。
     * 请注意，运行此程序可能需要一些时间，因为输出的简历
     * 会相当长，模型需要一定时间处理。
     */

    // 设置日志级别
    static {
        CustomLogging.setLevel(LogLevels.PRETTY, 300);  // 控制从模型调用中看到的信息量
    }

    // 1. 定义驱动智能体的模型
    private static final ChatModel CHAT_MODEL = ChatModelProvider.createChatModel();

    public static void main(String[] args) throws IOException {

        // 2. 在 agent_interfaces/CvGenerator.java 中定义智能体行为

        // 3. 使用 AgenticServices 创建智能体
        CvGenerator cvGenerator = AgenticServices
                .agentBuilder(CvGenerator.class)
                .chatModel(CHAT_MODEL)
                .outputKey("masterCv") // 我们可以选择性地定义输出对象的键
                .build();

        // 4. 从 resources/documents/user_life_story.txt 加载文本文件
        String lifeStory = StringLoader.loadFromResource("/documents/user_life_story.txt");

        // 5. 调用智能体生成简历
        String cv = cvGenerator.generateCv(lifeStory);

        // 6. 打印生成的简历
        System.out.println("=== CV ===");
        System.out.println(cv);

        // 在示例 1b 中，我们将构建相同的智能体但使用结构化输出

    }
}