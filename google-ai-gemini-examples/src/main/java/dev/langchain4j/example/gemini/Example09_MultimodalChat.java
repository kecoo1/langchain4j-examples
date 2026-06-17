package dev.langchain4j.example.gemini;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

/**
 * 演示使用 Google AI Gemini 的多模态聊天功能。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>随文本提示发送图片</li>
 *   <li>在聊天请求中使用图片 URL</li>
 *   <li>在单条消息中组合多种内容类型</li>
 * </ul>
 *
 * <p>Gemini 支持多种多模态输入，包括图片、音频、视频和 PDF。
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 */
public class Example09_MultimodalChat {

    public static void main(String[] args) {
        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-2.5-flash-lite")
                .build();

        // 使用公开图片 URL 的示例
        String imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3a/Cat03.jpg/1200px-Cat03.jpg";

        UserMessage userMessage = UserMessage.from(
                ImageContent.from(imageUrl),
                TextContent.from("What do you see in this image? Describe it in detail.")
        );

        System.out.println("Sending image with question to Gemini...\n");

        ChatResponse response = model.chat(userMessage);

        System.out.println("Response:");
        System.out.println(response.aiMessage().text());
    }
}