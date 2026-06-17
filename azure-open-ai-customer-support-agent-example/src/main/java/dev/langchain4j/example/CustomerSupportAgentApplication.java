package dev.langchain4j.example;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.TokenWindowChatMemory;
import dev.langchain4j.model.TokenCountEstimator;
import dev.langchain4j.model.azure.AzureOpenAiTokenCountEstimator;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.util.Scanner;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocument;

@SpringBootApplication
public class CustomerSupportAgentApplication {

    private static final Logger log = LoggerFactory.getLogger(CustomerSupportAgentApplication.class);

    /**
     * 既可以运行此类（CustomerSupportAgentApplication）进行交互式对话，
     * 也可以运行 CustomerSupportAgentApplicationTest 查看模拟对话。
     */

    @Bean
    ApplicationRunner interactiveRunner(CustomerSupportAgent agent) {
        return args -> {
            try (Scanner scanner = new Scanner(System.in)) {
                while (true) {
                    log.info("==================================================");
                    log.info("User: ");
                    String userQuery = scanner.nextLine();
                    log.info("==================================================");

                    if ("exit".equalsIgnoreCase(userQuery)) {
                        break;
                    }

                    String agentAnswer = agent.answer(userQuery);
                    log.info("==================================================");
                    log.info("Agent: " + agentAnswer);
                }
            }
        };
    }

    @Bean
    ChatMemory chatMemory(TokenCountEstimator tokenizer) {
        return TokenWindowChatMemory.withMaxTokens(1000, tokenizer);
    }

    @Bean
    ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {

        // 您需要调整这些参数以找到最佳设置，这取决于两个主要因素：
        // - 数据的性质
        // - 所使用的嵌入模型
        int maxResults = 1;
        double minScore = 0.6;

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(maxResults)
                .minScore(minScore)
                .build();
    }

    @Bean
    EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }

    @Bean
    EmbeddingStore<TextSegment> embeddingStore(EmbeddingModel embeddingModel,
                                               ResourceLoader resourceLoader,
                                               TokenCountEstimator tokenCountEstimator) throws IOException {

        // 通常情况下，您应该已经用数据填充了嵌入存储。
        // 但为了本演示的目的，我们将：

        // 1. 创建一个内存中的嵌入存储
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // 2. 加载示例文档（"Miles of Smiles" 使用条款）
        Resource resource = resourceLoader.getResource("classpath:miles-of-smiles-terms-of-use.txt");
        Document document = loadDocument(resource.getFile().toPath(), new TextDocumentParser());

        // 3. 将文档分割为每段 100 个 token 的片段
        // 4. 将片段转换为嵌入向量
        // 5. 将嵌入向量存储到嵌入存储中
        // 这些步骤都可以手动完成，但我们将使用 EmbeddingStoreIngestor 来自动化这一过程：
        DocumentSplitter documentSplitter = DocumentSplitters.recursive(100, 0, tokenCountEstimator);
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(documentSplitter)
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
        ingestor.ingest(document);

        return embeddingStore;
    }

    @Bean
    TokenCountEstimator tokenCountEstimator() {
        return new AzureOpenAiTokenCountEstimator("gpt-4o-mini");
    }

    public static void main(String[] args) {
        SpringApplication.run(CustomerSupportAgentApplication.class, args);
    }
}
