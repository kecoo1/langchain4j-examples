package dev.langchain4j.example.gemini;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchema;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import dev.langchain4j.model.chat.request.json.JsonIntegerSchema;
import dev.langchain4j.model.chat.request.json.JsonArraySchema;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.data.message.UserMessage;

import java.util.List;

/**
 * 演示使用 Google AI Gemini 的结构化 JSON 响应。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>为预期的响应结构定义 JSON 模式</li>
 *   <li>配置模型返回匹配模式的响应</li>
 *   <li>从模型响应中解析结构化数据</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 *
 * <p>了解更多 <a href="https://docs.langchain4j.dev/tutorials/structured-outputs">信息</a></p>
 */
public class Example05_ChatWithJsonResponse {

    public static void main(String[] args) {
        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-2.5-flash-lite")
                .build();

        JsonObjectSchema personSchema = JsonObjectSchema.builder()
                .addStringProperty("name")
                .addIntegerProperty("age")
                .addStringProperty("occupation")
                .addProperty("hobbies", JsonArraySchema.builder()
                        .items(new JsonStringSchema())
                        .build())
                .required("name", "age", "occupation", "hobbies")
                .build();

        ResponseFormat responseFormat = ResponseFormat.builder()
                .type(ResponseFormat.JSON.type())
                .jsonSchema(JsonSchema.builder().name("person").rootElement(personSchema).build())
                .build();

        ChatRequest request = ChatRequest.builder()
                .messages(List.of(UserMessage.from(
                        "Generate a fictional person with a name, age, occupation, and 3 hobbies.")))
                .responseFormat(responseFormat)
                .build();

        ChatResponse response = model.chat(request);

        System.out.println("Structured JSON response:");
        System.out.println(response.aiMessage().text());
    }
}