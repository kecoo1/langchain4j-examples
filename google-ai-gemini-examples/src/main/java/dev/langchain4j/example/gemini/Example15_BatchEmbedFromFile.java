package dev.langchain4j.example.gemini;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.batch.BatchResponse;
import dev.langchain4j.model.batch.BatchState;
import dev.langchain4j.model.googleai.BatchRequestResponse.BatchFileRequest;
import dev.langchain4j.model.googleai.GeminiFiles;
import dev.langchain4j.model.googleai.GoogleAiGeminiBatchEmbeddingModel;
import dev.langchain4j.model.googleai.jsonl.JsonLinesWriters;
import dev.langchain4j.model.output.Response;

import java.nio.file.Files;
import java.util.List;

/**
 * 演示使用 Google AI Gemini 的基于文件的批量嵌入处理。
 *
 * <p>基于文件的批处理适用于超过 20MB 内联限制的超大批次。
 * 工作流程如下：
 * <ol>
 *   <li>将批量请求写入本地 JSONL 文件</li>
 *   <li>使用 Gemini Files API 上传文件</li>
 *   <li>提交引用上传文件的批量作业</li>
 *   <li>轮询完成状态并检索结果</li>
 *   <li>处理结果</li>
 * </ol>
 *
 * <p>优势：
 * <ul>
 *   <li>相比交互式请求成本降低 50%</li>
 *   <li>24 小时周转 SLO</li>
 *   <li>支持超过 20MB 的批次</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 */
public class Example15_BatchEmbedFromFile {

    public static void main(String[] args) throws Exception {
        var apiKey = System.getenv("GOOGLE_AI_GEMINI_API_KEY");

        GoogleAiGeminiBatchEmbeddingModel batchModel = GoogleAiGeminiBatchEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-embedding-001")
                .logRequestsAndResponses(true)
                .build();

        var geminiFiles = GeminiFiles.builder().apiKey(apiKey).build();

        // 每个请求都配有一个唯一键，以便结果可以关联回输入。
        var segments = List.of(
                new BatchFileRequest<>("ai-text", TextSegment.from("Artificial intelligence is transforming industries worldwide.")),
                new BatchFileRequest<>("ml-text", TextSegment.from("Machine learning enables computers to learn from data.")),
                new BatchFileRequest<>("nlp-text", TextSegment.from("Natural language processing helps machines understand human language.")),
                new BatchFileRequest<>("dl-text", TextSegment.from("Deep learning uses neural networks with multiple layers."))
        );

        // 步骤 1：将请求写入本地 JSONL 文件
        var tempFile = Files.createTempFile("batch-embed-requests-", ".jsonl");
        System.out.println("Writing batch embedding requests to: " + tempFile);
        try (var writer = JsonLinesWriters.streaming(tempFile)) {
            batchModel.writeBatchToFile(writer, segments);
        }

        // 验证 JSONL 内容
        System.out.println("JSONL content:");
        Files.readAllLines(tempFile).forEach(line -> System.out.println("  " + line));

        // 步骤 2：使用 Gemini Files API 上传文件
        System.out.println("\nUploading file to Gemini Files API...");
        var uploadedFile = geminiFiles.uploadFile(tempFile, "batch-embed-requests.jsonl");
        System.out.println("Uploaded file URI: " + uploadedFile.uri());
        System.out.println("File state: " + uploadedFile.state());

        // 等待文件变为 ACTIVE 状态
        while (uploadedFile.isProcessing()) {
            System.out.println("  Waiting for file to become active...");
            Thread.sleep(2000);
            uploadedFile = geminiFiles.getMetadata(uploadedFile.name());
        }

        if (!uploadedFile.isActive()) {
            System.err.println("File upload failed: " + uploadedFile.state());
            return;
        }

        System.out.println("File is now ACTIVE");

        // 步骤 3：从上传的文件提交批量嵌入作业
        System.out.println("\nSubmitting batch embedding job from uploaded file...");
        BatchResponse<Response<Embedding>> response = batchModel.submit("file-based-embedding-batch", uploadedFile);
        var batchId = response.batchId();

        System.out.println("Batch created: " + batchId);
        System.out.println("Polling for completion...");

        // 步骤 4：轮询直到批次达到终态
        while (!response.state().isTerminal()) {
            Thread.sleep(5000);
            response = batchModel.retrieve(batchId);
            System.out.println("  State: " + response.state());
        }

        // 步骤 5：处理结果
        if (response.state() == BatchState.SUCCEEDED) {
            System.out.println("\nBatch completed successfully!");
            System.out.println("Results:");

            var responses = response.responses();
            for (int i = 0; i < responses.size(); i++) {
                Embedding embedding = responses.get(i).content();
                System.out.println("\n  " + (i + 1) + ". " + segments.get(i).key());
                System.out.println("     Dimension: " + embedding.dimension());
                System.out.print("     Vector (first 5 values): [");
                for (int j = 0; j < 5 && j < embedding.vector().length; j++) {
                    System.out.printf("%.6f%s", embedding.vector()[j], j < 4 ? ", " : "");
                }
                System.out.println("]");
            }
        } else {
            System.err.println("Batch did not succeed. State: " + response.state() + ", errors: " + response.errors());
        }

        // 清理
        System.out.println("\nCleaning up...");
        batchModel.deleteBatchJob(batchId);
        System.out.println("Batch job deleted.");

        geminiFiles.deleteFile(uploadedFile.name());
        System.out.println("Uploaded file deleted.");

        Files.deleteIfExists(tempFile);
        System.out.println("Local temp file deleted.");
    }
}
