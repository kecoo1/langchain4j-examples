package dev.langchain4j.example.gemini;

import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.googleai.GoogleAiGeminiStreamingChatModel;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * 演示使用 Google AI Gemini 的流式聊天响应。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>创建 {@link GoogleAiGeminiStreamingChatModel}</li>
 *   <li>实时接收生成的令牌</li>
 *   <li>处理完成和错误回调</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 */
public class Example02_StreamingChat {
     static class WaitingChatResponseHandler implements StreamingChatResponseHandler {
        // 用于等待响应的 Future
        private final CompletableFuture<ChatResponse> futureResponse = new CompletableFuture<>();

        @Override
        public void onPartialResponse(String partialResponse) {
            System.out.print(partialResponse);
        }

        @Override
        public void onCompleteResponse(ChatResponse completeResponse) {
            System.out.println("\n\n--- Complete ---");
            System.out.println("Finish reason: " + completeResponse.finishReason());
            System.out.println("Tokens used: " + completeResponse.tokenUsage().totalTokenCount());
            System.out.println("Completed message text: " + completeResponse.aiMessage().text());
            futureResponse.complete(completeResponse);
        }

        @Override
        public void onError(Throwable error) {
            System.err.println("Error: " + error.getMessage());
        }
    };

    public static void main(String[] args) throws InterruptedException, ExecutionException, TimeoutException {
        var model = GoogleAiGeminiStreamingChatModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-2.5-flash-lite")
                .build();

        // 设置处理器 - 定义收到消息时的行为。
        var handler = new WaitingChatResponseHandler();

        // 发送聊天请求。当 Gemini 返回令牌时，将开始调用 onPartialResponse，
        // 然后在 Gemini 完成后调用 onCompleteResponse（包含完整消息）。
        model.chat("Explain quantum computing in simple terms", handler);

        // 等待 Future 完成或 60 秒超时，以先到者为准。
        handler.futureResponse.get(60, SECONDS);
    }
}