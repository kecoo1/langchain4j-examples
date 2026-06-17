package dev.langchain4j.example.gemini;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GeminiThinkingConfig;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

/**
 * 演示 Google AI Gemini 的思考/推理能力。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>使用 {@link GeminiThinkingConfig} 启用思考模式</li>
 *   <li>配置思考预算（推理的令牌限制）</li>
 *   <li>访问模型的推理过程及最终响应</li>
 * </ul>
 *
 * <p>思考模式允许模型在提供最终答案之前进行逐步推理，
 * 这对于复杂问题尤其有用。
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 */
public class Example10_ChatWithThinking {

    public static void main(String[] args) {
        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-2.5-flash-lite")
                .thinkingConfig(GeminiThinkingConfig.builder()
                        .thinkingBudget(2048)
                        .build())
                .returnThinking(true)
                .build();

        String problem = """
                You are in a room with three light switches, each controlling one of three light bulbs in another room
                you cannot see from where you are. You can flip the switches as many times as you want, but you can
                only enter the room with the bulbs once. How do you determine which switch controls which bulb?
                """;

        System.out.println("Problem: " + problem);
        System.out.println("Asking Gemini with thinking enabled...\n");

        ChatResponse response = model.chat(UserMessage.from(problem));

        // 显示思考过程（如果可用）
        if (response.aiMessage().thinking() != null) {
            System.out.println("=== Thinking Process ===");
            System.out.println(response.aiMessage().thinking());
            System.out.println();
        }

        System.out.println("=== Final Answer ===");
        System.out.println(response.aiMessage().text());
    }
}