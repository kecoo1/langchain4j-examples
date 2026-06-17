package dev.langchain4j.example.gemini;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.batch.BatchResponse;
import dev.langchain4j.model.batch.BatchState;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GeminiBatchRequest;
import dev.langchain4j.model.googleai.GoogleAiGeminiBatchChatModel;

import java.util.List;

/**
 * 演示使用 Google AI Gemini 的内联批量聊天处理。
 *
 * <p>批量处理适用于大规模非紧急任务，具有以下优势：
 * <ul>
 *   <li>相比交互式请求成本降低 50%</li>
 *   <li>24 小时周转 SLO</li>
 *   <li>每批最多 20MB 的内联请求</li>
 * </ul>
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>创建批量聊天模型</li>
 *   <li>以内联批处理方式提交多个聊天请求</li>
 *   <li>轮询批量处理完成状态</li>
 *   <li>检索和处理批量结果</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 */
public class Example12_BatchChatInline {

    private static final String MODEL_NAME = "gemini-2.5-flash-lite";

    public static void main(String[] args) throws Exception {
        var batchModel = GoogleAiGeminiBatchChatModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName(MODEL_NAME)
                .logRequestsAndResponses(true)
                .build();

        var requests = List.of(
                ChatRequest.builder()
                        .modelName(MODEL_NAME)
                        .messages(UserMessage.from("What is the capital of France?"))
                        .build(),
                ChatRequest.builder()
                        .modelName(MODEL_NAME)
                        .messages(UserMessage.from("What is the capital of Japan?"))
                        .build(),
                ChatRequest.builder()
                        .modelName(MODEL_NAME)
                        .messages(UserMessage.from("What is the capital of Brazil?"))
                        .build()
        );

        System.out.println("Submitting batch with " + requests.size() + " requests...");

        // 提交批处理。返回的响应包含批次 ID 及其当前状态。
        BatchResponse<ChatResponse> response =
                batchModel.submit(GeminiBatchRequest.from(requests, "capitals-batch", 0L));
        var batchId = response.batchId();

        System.out.println("Batch created: " + batchId);
        System.out.println("Polling for completion...");

        // 轮询直到批次达到终态。
        while (!response.state().isTerminal()) {
            Thread.sleep(5000);
            response = batchModel.retrieve(batchId);
            System.out.println("  State: " + response.state());
        }

        // 处理结果。
        if (response.state() == BatchState.SUCCEEDED) {
            System.out.println("\nBatch completed successfully!");
            System.out.println("Results:");

            var responses = response.responses();
            for (int i = 0; i < responses.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + responses.get(i).aiMessage().text());
            }
        } else {
            System.err.println("Batch did not succeed. State: " + response.state() + ", errors: " + response.errors());
        }

        // 清理。
        batchModel.deleteBatchJob(batchId);
        System.out.println("\nBatch job deleted.");
    }
}
