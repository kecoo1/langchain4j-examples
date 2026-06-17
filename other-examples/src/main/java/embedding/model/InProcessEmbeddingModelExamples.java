package embedding.model;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;
import dev.langchain4j.store.embedding.CosineSimilarity;

import java.io.IOException;

public class InProcessEmbeddingModelExamples {

    static class Pre_Packaged_In_Process_Embedding_Model_Example {

        public static void main(String[] args) throws IOException {

            String text = "Let's demonstrate that embedding can be done within a Java process and entirely offline.";

            // 需要 "langchain4j-embeddings-all-minilm-l6-v2" Maven/Gradle 依赖，请参阅 pom.xml
            EmbeddingModel embeddingModel = new AllMiniLmL6V2EmbeddingModel();

            Embedding inProcessEmbedding = embeddingModel.embed(text).content();
            System.out.println(inProcessEmbedding);

            // 取消注释以与 HuggingFace 生成的 embedding 进行比较
            // EmbeddingModel huggingFaceEmbeddingModel = HuggingFaceEmbeddingModel.builder()
            //        .accessToken(System.getenv("HF_API_KEY"))
            //        .modelId("sentence-transformers/all-MiniLM-L6-v2")
            //        .build();

            //Embedding huggingFaceEmbedding = huggingFaceEmbeddingModel.embed(text).content();

            //System.out.println(CosineSimilarity.between(inProcessEmbedding, huggingFaceEmbedding));
            // 1.000000001963221 <- 这表明由离线进程内 all-MiniLM-L6-v2 模型创建的 embedding
            // 与使用 HuggingFace API 生成的 embedding 几乎相同。
        }
    }

    static class Custom_In_Process_Embedding_Model_Example {

        public static void main(String[] args) throws IOException {

            // 你可以使用 Hugging Face 的许多 embedding 模型。
            // https://huggingface.co/Xenova 仓库有很多流行的模型已转换为 ONNX 格式。

            // 例如，https://huggingface.co/Xenova/multilingual-e5-large
            // 前往 "Files and versions"：https://huggingface.co/Xenova/multilingual-e5-large/tree/main
            // 下载 "tokenizer.json"：https://huggingface.co/Xenova/multilingual-e5-large/resolve/main/tokenizer.json?download=true
            // 前往 "onnx" 目录：https://huggingface.co/Xenova/multilingual-e5-large/tree/main/onnx
            // 下载 "model_quantized.onnx"：https://huggingface.co/Xenova/multilingual-e5-large/resolve/main/onnx/model_quantized.onnx?download=true
            // 前往原始模型仓库：https://huggingface.co/intfloat/multilingual-e5-large
            // 前往 "Files and versions"：https://huggingface.co/intfloat/multilingual-e5-large/tree/main
            // 前往 "1_Pooling"：https://huggingface.co/intfloat/multilingual-e5-large/tree/main/1_Pooling
            // 前往 "config.json"：https://huggingface.co/intfloat/multilingual-e5-large/blob/main/1_Pooling/config.json
            // 注意 "pooling_mode_mean_tokens": true，这意味着我们需要使用 PoolingMode.MEAN

            // 你也可以按照此指南将任何其他模型转换为 ONNX 格式：https://huggingface.co/docs/optimum/exporters/onnx/usage_guides/export_a_model

            // 需要 "langchain4j-embeddings" Maven/Gradle 依赖，请参阅 pom.xml
            EmbeddingModel custom = new OnnxEmbeddingModel(
                    "C:\\dev\\repo\\langchain4j-embeddings\\langchain4j-embeddings-all-minilm-l6-v2\\target\\classes\\ololo\\all-minilm-l6-v2.onnx",
                    "C:\\dev\\repo\\langchain4j-embeddings\\langchain4j-embeddings-all-minilm-l6-v2\\target\\classes\\all-minilm-l6-v2-tokenizer.json",
                    PoolingMode.MEAN
            );

            AllMiniLmL6V2EmbeddingModel packaged = new AllMiniLmL6V2EmbeddingModel();

            String englishText = "Hello, how are you doing?";

            Embedding customEmbedding = custom.embed(englishText).content();
            Embedding packagedEmbedding = packaged.embed(englishText).content();

            System.out.println(CosineSimilarity.between(customEmbedding, packagedEmbedding));
        }
    }
}
