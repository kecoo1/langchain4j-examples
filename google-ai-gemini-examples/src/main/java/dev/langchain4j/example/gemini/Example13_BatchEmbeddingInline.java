package dev.langchain4j.example.gemini;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.batch.BatchResponse;
import dev.langchain4j.model.batch.BatchState;
import dev.langchain4j.model.googleai.GeminiBatchRequest;
import dev.langchain4j.model.googleai.GoogleAiGeminiBatchEmbeddingModel;
import dev.langchain4j.model.output.Response;

import java.util.List;

/**
 * 演示使用 Google AI Gemini 的内联批量嵌入处理。
 *
 * <p>批量处理适用于大规模非紧急嵌入任务，具有以下优势：
 * <ul>
 *   <li>相比交互式请求成本降低 50%</li>
 *   <li>24 小时周转 SLO</li>
 *   <li>每批最多 20MB 的内联请求</li>
 *   <li>每批请求最多 100 个文本段</li>
 * </ul>
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>创建批量嵌入模型</li>
 *   <li>以内联批处理方式提交多个文本段</li>
 *   <li>轮询批量处理完成状态</li>
 *   <li>检索和处理嵌入结果</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 */
public class Example13_BatchEmbeddingInline {

    public static void main(String[] args) throws Exception {
        GoogleAiGeminiBatchEmbeddingModel batchModel = GoogleAiGeminiBatchEmbeddingModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-embedding-001")
                .logRequestsAndResponses(true)
                .build();

        List<TextSegment> segments = List.of(
                TextSegment.from("Artificial intelligence is transforming industries worldwide."),
                TextSegment.from("Machine learning models require large datasets for training."),
                TextSegment.from("Natural language processing enables computers to understand text.")
        );

        System.out.println("Submitting batch with " + segments.size() + " text segments...");

        // 提交批处理。返回的响应包含批次 ID 及其当前状态。
        BatchResponse<Response<Embedding>> response =
                batchModel.submit(GeminiBatchRequest.from(segments, "embeddings-batch", 1L));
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
            System.out.println("Embeddings:");

            var responses = response.responses();
            for (int i = 0; i < responses.size(); i++) {
                Embedding embedding = responses.get(i).content();
                System.out.printf("  %d. Dimension: %d, First 10 values: [", i + 1, embedding.dimension());
                float[] vector = embedding.vector();
                for (int j = 0; j < Math.min(10, vector.length); j++) {
                    System.out.printf("%.4f%s", vector[j], j < 9 ? ", " : "");
                }
                System.out.println("...]");
            }
        } else {
            System.err.println("Batch did not succeed. State: " + response.state() + ", errors: " + response.errors());
        }

        // 清理。
        batchModel.deleteBatchJob(batchId);
        System.out.println("\nBatch job deleted.");
    }
}
