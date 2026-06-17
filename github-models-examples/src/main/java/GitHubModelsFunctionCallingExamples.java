import dev.langchain4j.agent.tool.*;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.github.GitHubModelsChatModel;
import dev.langchain4j.service.tool.DefaultToolExecutor;
import dev.langchain4j.service.tool.ToolExecutor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static dev.langchain4j.data.message.UserMessage.userMessage;
import static dev.langchain4j.model.github.GitHubModelsChatModelName.GPT_4_O_MINI;

public class GitHubModelsFunctionCallingExamples {

    /**
     * 此示例演示了如何以编程方式配置底层工具 API，例如 ToolSpecification、
     * ToolExecutionRequest 和 ToolExecutor。
     * 但建议使用更高级别的 API，如 https://docs.langchain4j.dev/tutorials/tools/#high-level-tool-api 所示
     * <p>
     * 本示例包含 4 个不同的步骤：
     * 1. 指定工具（WeatherTools）和查询（"What will the weather be like in London tomorrow?"）
     * 2. 模型生成函数参数（模型决定调用哪些工具）
     * 3. 用户执行函数以获取工具结果（使用 ToolExecutor）
     * 4. 模型基于查询和工具结果生成最终响应
     */
    static class Weather_From_Manual_Configuration {

        static GitHubModelsChatModel model = GitHubModelsChatModel.builder()
                .gitHubToken(System.getenv("GITHUB_TOKEN"))
                .modelName(GPT_4_O_MINI)
                .logRequestsAndResponses(true)
                .build();

        public static void main(String[] args)  {

            // 步骤 1：用户指定工具和查询
            // 工具
            WeatherTools weatherTools = new WeatherTools();
            List<ToolSpecification> toolSpecifications = ToolSpecifications.toolSpecificationsFrom(weatherTools);
            // 用户查询
            List<ChatMessage> chatMessages = new ArrayList<>();
            UserMessage userMessage = userMessage("What will the weather be like in London tomorrow?");
            chatMessages.add(userMessage);

            ChatRequest request = ChatRequest.builder()
                    .messages(chatMessages)
                    .toolSpecifications(toolSpecifications)
                    .build();

            // 步骤 2：模型生成函数参数
            AiMessage aiMessage = model.chat(request).aiMessage();
            List<ToolExecutionRequest> toolExecutionRequests = aiMessage.toolExecutionRequests();
            System.out.println("Out of the " + toolSpecifications.size() + " functions declared in WeatherTools, " + toolExecutionRequests.size() + " will be invoked:");
            toolExecutionRequests.forEach(toolExecutionRequest -> {
                System.out.println("Function name: " + toolExecutionRequest.name());
                System.out.println("Function args:" + toolExecutionRequest.arguments());
            });
            chatMessages.add(aiMessage);


            // 步骤 3：用户执行函数以获取工具结果
            toolExecutionRequests.forEach(toolExecutionRequest -> {
                ToolExecutor toolExecutor = new DefaultToolExecutor(weatherTools, toolExecutionRequest);
                System.out.println("Now let's execute the function " + toolExecutionRequest.name());
                String result = toolExecutor.execute(toolExecutionRequest, UUID.randomUUID().toString());
                ToolExecutionResultMessage toolExecutionResultMessages = ToolExecutionResultMessage.from(toolExecutionRequest, result);
                chatMessages.add(toolExecutionResultMessages);
            });


            // 步骤 4：模型生成最终响应
            AiMessage finalResponse = model.chat(chatMessages).aiMessage();
            System.out.println(finalResponse.text()); // 根据支付数据，交易 T1005 的支付状态为待处理。
        }
    }

    static class WeatherTools {

        @Tool("Returns the weather forecast for tomorrow for a given city")
        String getWeather(@P("The city for which the weather forecast should be returned") String city) {
            return "The weather tomorrow in " + city + " is 25°C";
        }

        @Tool("Returns the date for tomorrow")
        LocalDate getTomorrow() {
            return LocalDate.now().plusDays(1);
        }

        @Tool("Transforms Celsius degrees into Fahrenheit")
        double celsiusToFahrenheit(@P("The celsius degree to be transformed into fahrenheit") double celsius) {
            return (celsius * 1.8) + 32;
        }

        String iAmNotATool() {
            return "I am not a method annotated with @Tool";
        }
    }
}
