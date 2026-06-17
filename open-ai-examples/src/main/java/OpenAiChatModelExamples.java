import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatRequestParameters;

import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

public class OpenAiChatModelExamples {

    static class Simple_Prompt {

        public static void main(String[] args) {

            ChatModel chatModel = OpenAiChatModel.builder()
                    .apiKey(ApiKeys.OPENAI_API_KEY)
                    .modelName(GPT_4_O_MINI)
                    .build();

            String joke = chatModel.chat("Tell me a joke about Java");

            System.out.println(joke);
        }
    }

    static class Image_Inputs {

        public static void main(String[] args) {

            ChatModel chatModel = OpenAiChatModel.builder()
                    .apiKey(ApiKeys.OPENAI_API_KEY) // 请使用您自己的 OpenAI API 密钥
                    .modelName(GPT_4_O_MINI)
                    .maxTokens(50)
                    .build();

            UserMessage userMessage = UserMessage.from(
                    TextContent.from("What do you see?"),
                    ImageContent.from("https://upload.wikimedia.org/wikipedia/commons/4/47/PNG_transparency_demonstration_1.png")
            );

            ChatResponse chatResponse = chatModel.chat(userMessage);

            System.out.println(chatResponse.aiMessage().text());
        }
    }

    static class Setting_Common_ChatRequestParameters {

        public static void main(String[] args) {

            ChatRequestParameters defaultParameters = ChatRequestParameters.builder()
                    .modelName("gpt-4o")
                    .temperature(0.7)
                    .maxOutputTokens(100)
                    // 还有更多通用参数，详情请参阅 ChatRequestParameters
                    .build();

            ChatModel chatModel = OpenAiChatModel.builder()
                    .apiKey(ApiKeys.OPENAI_API_KEY)
                    .defaultRequestParameters(defaultParameters)
                    .logRequests(true)
                    .build();

            ChatRequestParameters parameters = ChatRequestParameters.builder()
                    .modelName("gpt-4o-mini")
                    .temperature(1.0)
                    .maxOutputTokens(50)
                    .build();

            ChatRequest chatRequest = ChatRequest.builder()
                    .messages(UserMessage.from("Tell me a funny story about Java"))
                    .parameters(parameters) // 与默认参数合并并覆盖之
                    .build();

            ChatResponse chatResponse = chatModel.chat(chatRequest);

            System.out.println(chatResponse);
        }
    }

    static class Setting_OpenAI_Specific_ChatRequestParameters {

        public static void main(String[] args) {

            OpenAiChatRequestParameters defaultParameters = OpenAiChatRequestParameters.builder()
                    .seed(12345) // OpenAI 特有参数
                    // 还有更多 OpenAI 特有参数，详情请参阅 OpenAiChatRequestParameters
                    .modelName("gpt-4o") // 通用参数
                    .temperature(0.7) // 通用参数
                    .maxOutputTokens(100) // 通用参数
                    .build();

            ChatModel chatModel = OpenAiChatModel.builder()
                    .apiKey(ApiKeys.OPENAI_API_KEY)
                    .defaultRequestParameters(defaultParameters)
                    .logRequests(true)
                    .build();

            OpenAiChatRequestParameters parameters = OpenAiChatRequestParameters.builder()
                    .seed(67890) // OpenAI 特有参数
                    .modelName("gpt-4o-mini") // 通用参数
                    .temperature(1.0) // 通用参数
                    .maxOutputTokens(50) // 通用参数
                    .build();

            ChatRequest chatRequest = ChatRequest.builder()
                    .messages(UserMessage.from("Tell me a funny story about Java"))
                    .parameters(parameters) // 与默认参数合并并覆盖之
                    .build();

            ChatResponse chatResponse = chatModel.chat(chatRequest);

            System.out.println(chatResponse);
        }
    }
}
