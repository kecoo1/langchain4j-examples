package dev.langchain4j.example.gemini;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.googleai.GoogleAiEmbeddingModel;
import dev.langchain4j.model.output.Response;

/**
 * 演示使用 Google AI Gemini 生成嵌入向量。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>创建 {@link GoogleAiEmbeddingModel}</li>
 *   <li>从文本生成嵌入向量</li>
 *   <li>访问嵌入向量的维度和值</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 *
 * <p>了解更多 <a href="https://ai.google.dev/gemini-api/docs/embeddings>信息</a></p>
 */
public class Example03_SimpleEmbedding {

    public static void main(String[] args) {
        GoogleAiEmbeddingModel model = GoogleAiEmbeddingModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-embedding-001")
                .outputDimensionality(1536)
                .build();

        Response<Embedding> response = model.embed("The quick brown fox jumps over the lazy dog.");

        Embedding embedding = response.content();

        System.out.println("Embedding dimension: " + embedding.dimension());
        System.out.println("First 10 values: ");
        for (int i = 0; i < 10; i++) {
            System.out.printf("  [%d]: %.6f%n", i, embedding.vector()[i]);
        }
    }
}