package dev.langchain4j.example.gemini;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.googleai.GeminiHarmBlockThreshold;
import dev.langchain4j.model.googleai.GeminiHarmCategory;
import dev.langchain4j.model.googleai.GeminiSafetySetting;

import java.util.List;

/**
 * 演示使用 Google AI Gemini 配置安全设置。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>为不同危害类别配置安全阈值</li>
 *   <li>自定义内容过滤行为</li>
 *   <li>在安全性与响应灵活性之间取得平衡</li>
 * </ul>
 *
 * <p>可用的危害类别：
 * <ul>
 *   <li>{@code HARM_CATEGORY_HARASSMENT}</li>
 *   <li>{@code HARM_CATEGORY_HATE_SPEECH}</li>
 *   <li>{@code HARM_CATEGORY_SEXUALLY_EXPLICIT}</li>
 *   <li>{@code HARM_CATEGORY_DANGEROUS_CONTENT}</li>
 * </ul>
 *
 * <p>可用阈值（从最严格到最宽松）：
 * <ul>
 *   <li>{@code BLOCK_LOW_AND_ABOVE}</li>
 *   <li>{@code BLOCK_MEDIUM_AND_ABOVE}</li>
 *   <li>{@code BLOCK_ONLY_HIGH}</li>
 *   <li>{@code BLOCK_NONE}</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 *
 * <p>了解更多 <a href="https://ai.google.dev/gemini-api/docs/safety-settings">信息</a></p>
 */
public class Example11_ChatWithSafetySettings {
    public static void main(String[] args) {
        List<GeminiSafetySetting> safetySettings = List.of(
                new GeminiSafetySetting(
                        GeminiHarmCategory.HARM_CATEGORY_HARASSMENT,
                        GeminiHarmBlockThreshold.BLOCK_MEDIUM_AND_ABOVE),
                new GeminiSafetySetting(
                        GeminiHarmCategory.HARM_CATEGORY_HATE_SPEECH,
                        GeminiHarmBlockThreshold.BLOCK_MEDIUM_AND_ABOVE),
                new GeminiSafetySetting(
                        GeminiHarmCategory.HARM_CATEGORY_SEXUALLY_EXPLICIT,
                        GeminiHarmBlockThreshold.BLOCK_MEDIUM_AND_ABOVE),
                new GeminiSafetySetting(
                        GeminiHarmCategory.HARM_CATEGORY_DANGEROUS_CONTENT,
                        GeminiHarmBlockThreshold.BLOCK_ONLY_HIGH)
        );

        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-2.5-flash-lite")
                .safetySettings(safetySettings)
                .build();

        System.out.println("Safety settings configured:");
        for (GeminiSafetySetting setting : safetySettings) {
            System.out.println("  " + setting.getCategory() + ": " + setting.getThreshold());
        }

        String prompt = "Explain common safety practices when handling kitchen knives.";

        System.out.println("\nPrompt: " + prompt);
        System.out.println("\nResponse:");

        ChatResponse response = model.chat(UserMessage.from(prompt));
        System.out.println(response.aiMessage().text());
    }
}