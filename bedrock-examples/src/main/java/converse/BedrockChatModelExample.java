package converse;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.PdfFileContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.bedrock.BedrockChatModel;
import dev.langchain4j.model.bedrock.BedrockChatRequestParameters;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.nio.file.Paths;

public class BedrockChatModelExample {

    static class Simple_Prompt {

        public static void main(String[] args) {

            // 请设置以下环境变量以进行身份验证：
            // AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY
            // 更多关于创建 API 密钥的信息：
            // https://docs.aws.amazon.com/bedrock/latest/userguide/api-setup.html
            ChatModel chatModel = BedrockChatModel.builder()
                    .modelId("us.amazon.nova-lite-v1:0")
                    .build();

            String joke = chatModel.chat("Tell me a joke about Java");

            System.out.println(joke);
        }
    }

    static class Image_Inputs {

        public static void main(String[] args) {

            ChatModel chatModel = BedrockChatModel.builder()
                    .modelId("us.amazon.nova-lite-v1:0")
                    .build();

            UserMessage userMessage = UserMessage.from(
                    TextContent.from("What do you see?"),
                    ImageContent.from("https://upload.wikimedia.org/wikipedia/commons/4/47/PNG_transparency_demonstration_1.png")
            );

            ChatResponse chatResponse = chatModel.chat(userMessage);

            System.out.println(chatResponse.aiMessage().text());
        }
    }

    static class PDF_Inputs {

        public static void main(String[] args) {

            ChatModel chatModel = BedrockChatModel.builder()
                    .modelId("us.amazon.nova-lite-v1:0")
                    .build();

            UserMessage userMessage = UserMessage.from(
                    TextContent.from("Summarize attached document"),
                    PdfFileContent.from(Paths.get("bedrock-examples/src/main/resources/test-file.pdf").toUri())
            );

            ChatResponse chatResponse = chatModel.chat(userMessage);

            System.out.println(chatResponse.aiMessage().text());
        }
    }

    static class Setting_Common_ChatRequestParameters {

        public static void main(String[] args) {

            ChatRequestParameters defaultParameters = BedrockChatRequestParameters.builder()
                    .temperature(0.7)
                    .maxOutputTokens(100)
                    // 更多通用参数，请参阅 ChatRequestParameters
                    .build();

            ChatModel chatModel = BedrockChatModel.builder()
                    .modelId("us.amazon.nova-lite-v1:0")
                    .defaultRequestParameters(defaultParameters)
                    .logRequests(true)
                    .build();

            ChatRequestParameters parameters = BedrockChatRequestParameters.builder()
                    // 模型选择可通过请求参数覆盖
                    .modelName("anthropic.claude-3-haiku-20240307-v1:0")
                    .temperature(1.0)
                    .maxOutputTokens(50)
                    .build();

            ChatRequest chatRequest = ChatRequest.builder()
                    .messages(UserMessage.from("Tell me a funny story about Java"))
                    .parameters(parameters) // 合并并覆盖默认参数
                    .build();

            ChatResponse chatResponse = chatModel.chat(chatRequest);

            System.out.println(chatResponse);
        }
    }


    static class Enable_Thinking_ChatRequestParameters {

        public static void main(String[] args) {

            ChatRequestParameters defaultParameters = BedrockChatRequestParameters.builder()
                    // 启用推理，预算为 1024 个 token
                    .enableReasoning(1024)
                    .build();

            ChatModel chatModel = BedrockChatModel.builder()
                    .modelId("us.anthropic.claude-3-7-sonnet-20250219-v1:0")
                    .defaultRequestParameters(defaultParameters)
                    .logRequests(true)
                    .build();

            ChatRequest chatRequest = ChatRequest.builder()
                    .messages(UserMessage.from("Tell me a funny story about Java"))
                    .build();

            ChatResponse chatResponse = chatModel.chat(chatRequest);

            System.out.println(chatResponse);
        }
    }
}
