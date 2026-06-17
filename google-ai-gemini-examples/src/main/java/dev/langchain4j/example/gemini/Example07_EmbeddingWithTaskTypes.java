package dev.langchain4j.example.gemini;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.googleai.GoogleAiEmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiEmbeddingModel.TaskType;
import dev.langchain4j.model.output.Response;

/**
 * 演示使用 Google AI Gemini 在不同任务类型下生成嵌入向量。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>使用 {@link TaskType} 为不同用例配置嵌入向量</li>
 *   <li>生成针对检索查询与文档优化的嵌入向量</li>
 *   <li>比较不同任务类型的嵌入向量</li>
 * </ul>
 *
 * <p>任务类型包括：
 * <ul>
 *   <li>{@code RETRIEVAL_QUERY} - 用于搜索查询</li>
 *   <li>{@code RETRIEVAL_DOCUMENT} - 用于待搜索的文档</li>
 *   <li>{@code SEMANTIC_SIMILARITY} - 用于比较文本相似度</li>
 *   <li>{@code CLASSIFICATION} - 用于文本分类任务</li>
 *   <li>{@code CLUSTERING} - 用于对相似文本进行聚类</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 *
 * <p>了解更多 <a href="https://ai.google.dev/gemini-api/docs/embeddings#supported-task-types">信息</a></p>
 */
public class Example07_EmbeddingWithTaskTypes {

    public static void main(String[] args) {
        String apiKey = System.getenv("GOOGLE_AI_GEMINI_API_KEY");

        // 为搜索查询生成嵌入向量
        GoogleAiEmbeddingModel queryModel = GoogleAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-embedding-001")
                .taskType(TaskType.RETRIEVAL_QUERY)
                .build();

        String query = "What is machine learning?";
        Response<Embedding> queryEmbedding = queryModel.embed(query);
        System.out.println("Query embedding (RETRIEVAL_QUERY):");
        System.out.println("  Text: \"" + query + "\"");
        System.out.println("  Dimension: " + queryEmbedding.content().dimension());

        // 为待搜索的文档生成嵌入向量
        GoogleAiEmbeddingModel documentModel = GoogleAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-embedding-001")
                .taskType(TaskType.RETRIEVAL_DOCUMENT)
                .build();

        String document = "Machine learning is a subset of artificial intelligence that enables " +
                "systems to learn and improve from experience without being explicitly programmed.";
        Response<Embedding> documentEmbedding = documentModel.embed(document);
        System.out.println("\nDocument embedding (RETRIEVAL_DOCUMENT):");
        System.out.println("  Text: \"" + document.substring(0, 50) + "...\"");
        System.out.println("  Dimension: " + documentEmbedding.content().dimension());

        // 为语义相似度比较生成嵌入向量
        GoogleAiEmbeddingModel similarityModel = GoogleAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-embedding-001")
                .taskType(TaskType.SEMANTIC_SIMILARITY)
                .build();

        String text1 = "The cat sat on the mat.";
        String text2 = "A feline rested on the rug.";
        Response<Embedding> embedding1 = similarityModel.embed(text1);
        Response<Embedding> embedding2 = similarityModel.embed(text2);

        double similarity = cosineSimilarity(embedding1.content().vector(), embedding2.content().vector());

        System.out.println("\nSemantic similarity (SEMANTIC_SIMILARITY):");
        System.out.println("  Text 1: \"" + text1 + "\"");
        System.out.println("  Text 2: \"" + text2 + "\"");
        System.out.printf("  Cosine similarity: %.4f%n", similarity);
    }

    private static double cosineSimilarity(float[] a, float[] b) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}