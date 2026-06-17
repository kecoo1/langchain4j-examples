import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.TokenWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiTokenCountEstimator;

import static dev.langchain4j.data.message.UserMessage.userMessage;
import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

public class ChatMemoryExamples {

    /**
     * 此示例演示如何使用底层 {@link ChatMemory} API。
     * 有关使用 AI Services 的高级 API，请参阅 {@link ServiceWithMemoryExample}。
     */

    public static void main(String[] args) {

        ChatMemory chatMemory = TokenWindowChatMemory.withMaxTokens(300, new OpenAiTokenCountEstimator(GPT_4_O_MINI));

        ChatModel model = OpenAiChatModel.builder()
                .apiKey(ApiKeys.OPENAI_API_KEY)
                .modelName(GPT_4_O_MINI)
                .build();

        // 你对聊天记忆拥有完全控制权。
        // 你可以决定是否将特定消息添加到记忆中
        // （例如，你可能不想存储少样本示例以节省 token）。
        // 如果需要，你可以在保存前处理/修改消息。

        chatMemory.add(userMessage("Hello, my name is Klaus"));
        AiMessage answer = model.chat(chatMemory.messages()).aiMessage();
        System.out.println(answer.text()); // 你好 Klaus！我今天能帮你什么？
        chatMemory.add(answer);

        chatMemory.add(userMessage("What is my name?"));
        AiMessage answerWithName = model.chat(chatMemory.messages()).aiMessage();
        System.out.println(answerWithName.text()); // 你的名字是 Klaus。
        chatMemory.add(answerWithName);
    }
}
