import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;

import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

public class ServiceWithMemoryForEachUserExample {

    /**
     * 另请参阅 {@link ServiceWithPersistentMemoryForEachUserExample}。
     */

    interface Assistant {

        String chat(@MemoryId int memoryId, @UserMessage String userMessage);
    }

    public static void main(String[] args) {

        ChatModel model = OpenAiChatModel.builder()
                .apiKey(ApiKeys.OPENAI_API_KEY)
                .modelName(GPT_4_O_MINI)
                .build();

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(10))
                .build();

        System.out.println(assistant.chat(1, "Hello, my name is Klaus"));
        // 嗨 Klaus！我今天能帮你什么？

        System.out.println(assistant.chat(2, "Hello, my name is Francine"));
        // 你好 Francine！我今天能帮你什么？

        System.out.println(assistant.chat(1, "What is my name?"));
        // 你的名字是 Klaus。

        System.out.println(assistant.chat(2, "What is my name?"));
        // 你的名字是 Francine。
    }
}