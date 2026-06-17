package _2_naive;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import shared.Assistant;

import java.util.List;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocument;
import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;
import static shared.Utils.*;

public class Naive_RAG_Example {

    /**
     * 此示例演示了如何实现一个基础（naive）的检索增强生成（RAG）应用程序。
     * 所谓"naive"，是指我们不使用任何高级RAG技术。
     * 在与大语言模型（LLM）的每次交互中，我们将：
     * 1. 直接使用用户的查询。
     * 2. 使用嵌入模型对其进行嵌入。
     * 3. 使用查询的嵌入在嵌入存储（包含文档的小片段）中搜索最相关的X个片段。
     * 4. 将找到的片段附加到用户的查询中。
     * 5. 将组合后的输入（用户查询+片段）发送给LLM。
     * 6. 希望：
     * - 用户的查询表述良好，包含检索所需的全部细节。
     * - 找到的片段与用户的查询相关。
     */

    public static void main(String[] args) {

        // 创建一个了解我们文档的助手
        Assistant assistant = createAssistant("documents/miles-of-smiles-terms-of-use.txt");

        // 现在，开始与助手的对话。我们可以问类似这样的问题：
        // - 我可以取消预订吗？
        // - 我发生了事故，需要额外付费吗？
        startConversationWith(assistant);
    }

    private static Assistant createAssistant(String documentPath) {

        // 首先，创建一个聊天模型（也称LLM），它将回答我们的查询。
        // 在这个例子中，我们将使用OpenAI的gpt-4o-mini，但你可以选择任何支持的模型。
        // Langchain4j目前支持超过10种流行的LLM提供商。
        ChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(OPENAI_API_KEY)
                .modelName(GPT_4_O_MINI)
                .build();


        // 现在，加载我们想要用于RAG的文档。
        // 我们将使用一家虚构的租车公司"Miles of Smiles"的使用条款。
        // 在这个例子中，我们只导入一个文档，但你可以根据需要加载任意数量。
        // LangChain4j提供了从多种来源加载文档的内置支持：
        // 文件系统、URL、Amazon S3、Azure Blob Storage、GitHub、Tencent COS。
        // 此外，LangChain4j支持解析多种文档类型：
        // text、pdf、doc、xls、ppt。
        // 不过，你也可以手动从其他来源导入数据。
        DocumentParser documentParser = new TextDocumentParser();
        Document document = loadDocument(toPath(documentPath), documentParser);


        // 现在，我们需要将这个文档分割成更小的片段，也称为"块"。
        // 这种方法允许我们只向LLM发送与用户查询相关的片段，
        // 而不是整个文档。例如，如果用户询问取消政策，
        // 我们将识别并只发送与取消相关的片段。
        // 一个好的起点是使用递归文档分割器，它首先尝试
        // 按段落分割。如果段落太大无法放入单个片段，
        // 分割器将递归地按换行符分割，然后按句子，最后按单词，
        // 如有必要，以确保每段文本都能放入单个片段中。
        DocumentSplitter splitter = DocumentSplitters.recursive(300, 0);
        List<TextSegment> segments = splitter.split(document);


        // 现在，我们需要嵌入（也称为"向量化"）这些片段。
        // 嵌入是为了执行相似度搜索。
        // 在这个例子中，我们将使用本地的进程内嵌入模型，但你可以选择任何支持的模型。
        // Langchain4j目前支持超过10种流行的嵌入模型提供商。
        EmbeddingModel embeddingModel = new BgeSmallEnV15QuantizedEmbeddingModel();
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();


        // 接下来，我们将这些嵌入存储到嵌入存储（也称为"向量数据库"）中。
        // 该存储将用于在每次与LLM交互时搜索相关片段。
        // 为简单起见，此示例使用内存嵌入存储，但你可以选择任何支持的存储。
        // Langchain4j目前支持超过15种流行的嵌入存储。
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        embeddingStore.addAll(embeddings, segments);

        // 我们也可以使用EmbeddingStoreIngestor将上面的手动步骤隐藏在更简单的API背后。
        // 有关使用EmbeddingStoreIngestor的示例，请参见_01_Advanced_RAG_with_Query_Compression_Example。


        // 内容检索器负责根据用户查询检索相关内容。
        // 目前，它能够检索文本片段，但未来的增强将包括支持
        // 图像、音频等更多模态。
        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(2) // 每次交互将检索最相关的2个片段
                .minScore(0.5) // 检索至少与用户查询有些相似的片段
                .build();


        // 可选地，我们可以使用聊天记忆（chat memory），实现与LLM的来回对话，
        // 并使其能够记住之前的交互。
        // 目前，LangChain4j提供了两种聊天记忆实现：
        // MessageWindowChatMemory和TokenWindowChatMemory。
        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);


        // 最后一步是构建我们的AI服务，
        // 配置它使用我们上面创建的组件。
        return AiServices.builder(Assistant.class)
                .chatModel(chatModel)
                .contentRetriever(contentRetriever)
                .chatMemory(chatMemory)
                .build();
    }
}