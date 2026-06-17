package _1_easy;

import _2_naive.Naive_RAG_Example;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import shared.Assistant;

import java.util.List;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocuments;
import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;
import static shared.Utils.*;

public class Easy_RAG_Example {

    private static final ChatModel CHAT_MODEL = OpenAiChatModel.builder()
            .apiKey(OPENAI_API_KEY)
            .modelName(GPT_4_O_MINI)
            .build();

    /**
     * 此示例演示了如何实现一个"Easy RAG"（检索增强生成）应用程序。
     * 所谓"easy"，是指我们不会深入探讨解析、分割、嵌入等所有细节。
     * 所有"魔法"都隐藏在"langchain4j-easy-rag"模块中。
     * <p>
     * 如果你想学习如何在没有"Easy RAG"魔法的情况下进行RAG，请参阅 {@link Naive_RAG_Example}。
     */

    public static void main(String[] args) {

        // 首先，加载我们想要用于RAG的文档
        List<Document> documents = loadDocuments(toPath("documents/"), glob("*.txt"));

        // 其次，创建一个能够访问我们文档的助手
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(CHAT_MODEL) // 使用OpenAI LLM
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10)) // 记住最近的10条消息
                .contentRetriever(createContentRetriever(documents)) // 能够访问我们的文档
                .build();

        // 最后，开始与助手的对话。我们可以问类似这样的问题：
        // - 我可以取消预订吗？
        // - 我发生了事故，需要额外付费吗？
        startConversationWith(assistant);
    }

    private static ContentRetriever createContentRetriever(List<Document> documents) {

        // 这里，我们为文档及其嵌入创建一个空的内存存储。
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // 这里，我们将文档摄入到存储中。
        // 在底层，发生了很多"魔法"，但我们现在可以忽略它们。
        EmbeddingStoreIngestor.ingest(documents, embeddingStore);

        // 最后，从嵌入存储创建一个内容检索器。
        return EmbeddingStoreContentRetriever.from(embeddingStore);
    }
}