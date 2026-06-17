package dev.langchain4j.example.gemini;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

/**
 * 一个简单的示例，演示使用 Google AI Gemini 的基本聊天功能。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>使用构建器模式创建 {@link GoogleAiGeminiChatModel}</li>
 *   <li>发送简单的文本消息并接收响应</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量或通过其他方式获取 API 密钥。
 */
public class Example01_SimpleChat {
    public static void main(String[] args) {
        String apiKey = System.getenv("GOOGLE_AI_GEMINI_API_KEY");
        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-2.5-flash-lite")
                .build();

        String response = model.chat("What is the capital of France?");

        System.out.println(response);
    }
}