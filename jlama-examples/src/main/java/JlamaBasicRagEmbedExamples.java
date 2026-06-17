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
import dev.langchain4j.model.jlama.JlamaChatModel;
import dev.langchain4j.model.jlama.JlamaEmbeddingModel;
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
import static java.util.stream.Collectors.joining;

public class JlamaBasicRagEmbedExamples {

    static class Chat_Story_From_My_Document {

        public static void main(String[] args) {

            // 在这个非常简单的示例中，我们获取要用于 RAG 的数据。
            // 我们将使用 National Geographic 关于 Llama 起源的历史 https://www.nationalgeographic.es/animales/llama。
            Document document = loadDocument(toPath("example-files/story-about-origin-of-the-llama.txt"), new TextDocumentParser());

            // 在 RAG 系统中，将文档分割成更小的块至关重要，这样可以更有效地
            // 在后续的检索过程中识别和检索最相关的信息
            DocumentSplitter splitter = DocumentSplitters.recursive(200, 0);
            List<TextSegment> segments = splitter.split(document);

            // 现在，对于每个文本片段，我们需要创建文本嵌入向量，即文本在向量空间中的数值表示。
            EmbeddingModel embeddingModel = JlamaEmbeddingModel.builder().modelName("intfloat/e5-small-v2").build();
            List<Embedding> embeddings = embeddingModel.embedAll(segments).content();

            // 一旦获得文本嵌入向量，我们将它们存储在向量数据库中以实现高效的检索。
            // 为简单起见，此示例使用内存存储，但在生产环境中您可以选择任何兼容的外部存储。
            EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
            embeddingStore.addAll(embeddings, segments);

            // 每当用户提问时，我们也需要使用相同的嵌入模型为该问题创建嵌入向量。
            String question = "Who create the llamas?";
            Embedding questionEmbedding = embeddingModel.embed(question).content();

            // 我们可以在向量数据库上执行搜索，并根据用户问题检索最相关的文本块。
            EmbeddingSearchRequest embeddingSearchRequest = EmbeddingSearchRequest.builder()
                    .queryEmbedding(questionEmbedding)
                    .maxResults(3)
                    .minScore(0.7)
                    .build();
            List<EmbeddingMatch<TextSegment>> relevantEmbeddings = embeddingStore.search(embeddingSearchRequest).matches();

            // 现在我们可以将相关信息作为上下文信息提供到提示中。
            // 这是一个提示模板，我们可以在其中同时包含检索到的文本和用户问题。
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

            // 现在我们可以使用 Jlama 聊天模型基于上下文信息生成用户问题的答案。
            ChatModel chatModel = JlamaChatModel.builder()
                    .modelName("tjake/Llama-3.2-1B-Instruct-JQ4")
                    .temperature(0.2f) // 期望更聚焦和确定性的答案
                    .build();

            AiMessage aiMessage = chatModel.chat(prompt.toUserMessage()).aiMessage();
            String answer = aiMessage.text();
            System.out.println(answer); // 根据印加传说，美洲驼是由印加帝国的神话创始人创造的……
        }
    }

    static Path toPath(String fileName) {
        try {
            URL fileUrl = JlamaBasicRagEmbedExamples.class.getResource(fileName);
            return Paths.get(fileUrl.toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }
}
