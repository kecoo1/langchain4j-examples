package dev.langchain4j.example.gemini;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.googleai.GoogleAiGeminiTokenCountEstimator;

import java.util.List;

/**
 * 演示使用 Google AI Gemini 进行令牌计数。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>创建 {@link GoogleAiGeminiTokenCountEstimator}</li>
 *   <li>估算纯文本中的令牌数量</li>
 *   <li>估算单条和多条消息中的令牌数量</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 *
 * <p>了解更多 <a href="https://ai.google.dev/gemini-api/docs/tokens">信息</a></p>
 */
public class Example04_TokenCounting {

    public static void main(String[] args) {
        GoogleAiGeminiTokenCountEstimator tokenEstimator = GoogleAiGeminiTokenCountEstimator.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-2.5-flash-lite")
                .build();

        // 统计纯文本中的令牌数量
        String text = "The quick brown fox jumps over the lazy dog.";
        int textTokens = tokenEstimator.estimateTokenCountInText(text);
        System.out.println("Plain Text token count: " + textTokens);

        // 统计单条消息中的令牌数量
        UserMessage userMessage = UserMessage.from("What is the capital of France?");
        int messageTokens = tokenEstimator.estimateTokenCountInMessage(userMessage);
        System.out.println("\nSingle message token count: " + messageTokens);

        // 统计多条消息中的令牌数量
        SystemMessage systemMessage = SystemMessage.from("You are a helpful assistant.");
        UserMessage question = UserMessage.from("Explain quantum computing in simple terms.");
        int conversationTokens = tokenEstimator.estimateTokenCountInMessages(List.of(systemMessage, question));
        System.out.println("\nConversation token count: " + conversationTokens);
    }
}