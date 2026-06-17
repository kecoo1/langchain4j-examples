import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.mistralai.MistralAiChatModel;
import dev.langchain4j.model.mistralai.MistralAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocument;
import static dev.langchain4j.model.mistralai.MistralAiChatModelName.MISTRAL_MEDIUM_LATEST;
import static dev.langchain4j.model.mistralai.MistralAiEmbeddingModelName.MISTRAL_EMBED;
import static java.util.stream.Collectors.joining;

public class MistralAiBasicRagEmbedExamples {

    static class Chat_Story_From_My_Document {

        public static void main(String[] args) {

            // 在这个非常简单的示例中，我们正在获取用于 RAG 的数据。
            // 我们将使用国家地理关于美洲驼起源的历史 https://www.nationalgeographic.es/animales/llama。
            Document document = loadDocument(toPath("example-files/story-about-origin-of-the-llama.txt"), new TextDocumentParser());

            // 在 RAG 系统中，将文档拆分为较小的块非常重要，以便更有效地
            // 在后续的检索过程中识别和检索最相关的信息
            DocumentSplitter splitter = DocumentSplitters.recursive(200, 0);
            List<TextSegment> segments = splitter.split(document);

            // 现在，对于每个文本块，我们需要创建文本嵌入，即文本在向量空间中的数值表示。
            // 当然，我们将为此使用 Mistral AI。
            EmbeddingModel embeddingModel = MistralAiEmbeddingModel.builder()
                    .apiKey(System.getenv("MISTRAL_AI_API_KEY"))
                    .modelName(MISTRAL_EMBED)
                    .build();
            List<Embedding> embeddings = embeddingModel.embedAll(segments).content();

            // 一旦获得文本嵌入，我们将把它们存储在向量数据库中，以便于处理和检索。
            // 为简单起见，此示例使用内存存储，但对于生产环境，你可以选择任何外部兼容的存储。
            EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
            embeddingStore.addAll(embeddings, segments);

            // 每当用户提出问题时，我们也需要使用相同的嵌入模型为该问题创建嵌入。
            String question = "Who create the llamas?";
            Embedding questionEmbedding = embeddingModel.embed(question).content();

            // 我们可以对向量数据库执行搜索，并根据用户问题检索最相关的文本块。
            EmbeddingSearchRequest embeddingSearchRequest = EmbeddingSearchRequest.builder()
                    .queryEmbedding(questionEmbedding)
                    .maxResults(3)
                    .minScore(0.7)
                    .build();
            List<EmbeddingMatch<TextSegment>> relevantEmbeddings = embeddingStore.search(embeddingSearchRequest).matches();

            // 现在我们可以将相关信息作为提示中的上下文信息提供。
            // 这是一个提示模板，我们可以在提示中包含检索到的文本和用户问题。
            PromptTemplate promptTemplate = PromptTemplate.from(
                    "Context information is below.:\n"
                            + "------------------\n"
                            + "{{information}}\n"
                            + "------------------\n"
                            + "Given the context information and not prior knowledge, answer the query.\n"
                            + "Query: {{question}}\n"
                            + "Answer:");
            String information = relevantEmbeddings.stream()
                    .map(match -> match.embedded().text())
                    .collect(joining("\n\n"));

            Map<String, Object> promptInputs = new HashMap<>();
            promptInputs.put("question", question);
            promptInputs.put("information", information);

            Prompt prompt = promptTemplate.apply(promptInputs);

            // 现在我们可以使用 Mistral AI 聊天模型，基于上下文信息生成对用户问题的答案。
            ChatModel chatModel = MistralAiChatModel.builder()
                    .apiKey(System.getenv("MISTRAL_AI_API_KEY"))
                    .modelName(MISTRAL_MEDIUM_LATEST)
                    .temperature(0.2) // 期望更专注和确定的回答
                    .logRequests(true)
                    .logResponses(true)
                    .build();

            AiMessage aiMessage = chatModel.chat(prompt.toUserMessage()).aiMessage();
            String answer = aiMessage.text();
            System.out.println(answer); // 根据印加传说，骆驼是由神话中的印加帝国创始人创造的……
        }
    }

    static Path toPath(String fileName) {
        try {
            URL fileUrl = MistralAiBasicRagEmbedExamples.class.getResource(fileName);
            return Paths.get(fileUrl.toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }
}
