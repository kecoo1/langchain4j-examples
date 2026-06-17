package _3_advanced;

import _2_naive.Naive_RAG_Example;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import dev.langchain4j.rag.query.transformer.QueryTransformer;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import shared.Assistant;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocument;
import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;
import static shared.Utils.*;

public class _01_Advanced_RAG_with_Query_Compression_Example {

    /**
     * 基本背景请参阅 {@link Naive_RAG_Example}。
     * <p>
     * LangChain4j中的高级RAG描述见：https://github.com/langchain4j/langchain4j/pull/538
     * <p>
     * 此示例演示了使用一种称为"查询压缩"的技术实现更复杂的RAG应用程序。
     * 通常情况下，用户的查询是引用对话早期部分的后续问题，
     * 缺乏有效检索所需的所有必要细节。
     * 例如，考虑以下对话：
     * 用户：John Doe的遗产是什么？
     * AI：John Doe是...
     * 用户：他什么时候出生的？
     * <p>
     * 在这种情况下，使用像"他什么时候出生的？"这样的查询进行基本RAG
     * 很可能无法找到关于John Doe的文章，因为查询中没有包含"John Doe"。
     * 查询压缩涉及获取用户的查询和之前的对话，然后要求LLM
     * 将其"压缩"成一个独立的查询。
     * LLM应生成类似"John Doe是什么时候出生的？"的查询。
     * 这种方法会增加一些延迟和成本，但显著提高了RAG过程的质量。
     * 值得注意的是，用于压缩的LLM不必与用于对话的LLM相同。
     * 例如，你可以使用专门为摘要训练的小型本地模型。
     */

    public static void main(String[] args) {

        Assistant assistant = createAssistant("documents/biography-of-john-doe.txt");

        // 首先，问"John Doe的遗产是什么？"
        // 然后，问"他什么时候出生的？"
        // 现在，查看日志：
        // 第一个查询没有被压缩，因为没有前面的上下文可供压缩。
        // 第二个查询则被压缩成了类似"John Doe是什么时候出生的？"的内容。
        startConversationWith(assistant);
    }

    private static Assistant createAssistant(String documentPath) {

        Document document = loadDocument(toPath(documentPath), new TextDocumentParser());

        EmbeddingModel embeddingModel = new BgeSmallEnV15QuantizedEmbeddingModel();

        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(300, 0))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        ingestor.ingest(document);

        ChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(OPENAI_API_KEY)
                .modelName(GPT_4_O_MINI)
                .build();

        // 我们将创建一个CompressingQueryTransformer，负责将
        // 用户的查询和之前的对话压缩成一个独立的查询。
        // 这将显著提高检索过程的质量。
        QueryTransformer queryTransformer = new CompressingQueryTransformer(chatModel);

        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(2)
                .minScore(0.6)
                .build();

        // RetrievalAugmentor是LangChain4j中RAG流程的入口点。
        // 可以根据需要配置它以自定义RAG行为。
        // 在后续示例中，我们将探索更多自定义选项。
        RetrievalAugmentor retrievalAugmentor = DefaultRetrievalAugmentor.builder()
                .queryTransformer(queryTransformer)
                .contentRetriever(contentRetriever)
                .build();

        return AiServices.builder(Assistant.class)
                .chatModel(chatModel)
                .retrievalAugmentor(retrievalAugmentor)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .build();
    }
}