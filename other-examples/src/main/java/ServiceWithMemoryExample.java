import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

public class ServiceWithMemoryExample {

    /**
     * 另请参阅 {@link ServiceWithMemoryForEachUserExample} 和 {@link ServiceWithPersistentMemoryExample}。
     * 有关底层 {@link ChatMemory} API 使用示例，请参阅 {@link ChatMemoryExamples}。
     */

    interface Assistant {

        String chat(String message);
    }

    public static void main(String[] args) {

        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);

        ChatModel model = OpenAiChatModel.builder()
                .apiKey(ApiKeys.OPENAI_API_KEY)
                .modelName(GPT_4_O_MINI)
                .build();

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .chatMemory(chatMemory)
                .build();

        String answer = assistant.chat("Hello! My name is Klaus.");
        System.out.println(answer); // 你好 Klaus！我今天能帮你什么？

        String answerWithName = assistant.chat("What is my name?");
        System.out.println(answerWithName); // 你的名字是 Klaus。
    }
}
