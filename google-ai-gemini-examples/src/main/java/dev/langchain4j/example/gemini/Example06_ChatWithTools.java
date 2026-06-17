package dev.langchain4j.example.gemini;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecifications;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

import java.util.ArrayList;
import java.util.List;

/**
 * 演示使用 Google AI Gemini 的工具/函数调用功能。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>使用 {@link Tool} 注解定义工具</li>
 *   <li>向模型提供工具规格说明</li>
 *   <li>处理工具执行请求并返回结果</li>
 *   <li>使用工具结果继续对话</li>
 * </ul>
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 *
 * <p>了解更多 <a href="https://docs.langchain4j.dev/tutorials/tools">信息</a></p>
 */
public class Example06_ChatWithTools {

    public static void main(String[] args) {
        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(System.getenv("GOOGLE_AI_GEMINI_API_KEY"))
                .modelName("gemini-2.5-flash-lite")
                .build();

        Calculator calculator = new Calculator();

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(UserMessage.from("What is 25 multiplied by 17, and then add 123 to the result?"));

        ChatRequest request = ChatRequest.builder()
                .messages(messages)
                .toolSpecifications(ToolSpecifications.toolSpecificationsFrom(calculator))
                .build();

        ChatResponse response = model.chat(request);
        AiMessage aiMessage = response.aiMessage();

        // 处理工具调用（如果有）
        while (aiMessage.hasToolExecutionRequests()) {
            System.out.println("Model requested tool execution:");

            messages.add(aiMessage);

            for (ToolExecutionRequest toolRequest : aiMessage.toolExecutionRequests()) {
                System.out.println("  Tool: " + toolRequest.name());
                System.out.println("  Arguments: " + toolRequest.arguments());

                String result = executeCalculatorTool(calculator, toolRequest);
                System.out.println("  Result: " + result);

                messages.add(ToolExecutionResultMessage.from(toolRequest, result));
            }

            // 使用工具结果继续对话
            request = ChatRequest.builder()
                    .messages(messages)
                    .toolSpecifications(ToolSpecifications.toolSpecificationsFrom(calculator))
                    .build();

            response = model.chat(request);
            aiMessage = response.aiMessage();
        }

        System.out.println("\nFinal response: " + aiMessage.text());
    }

    private static String executeCalculatorTool(Calculator calculator, ToolExecutionRequest request) {
        String args = request.arguments();

        // 为演示目的进行简单的 JSON 解析
        double a = extractNumber(args, "a");
        double b = extractNumber(args, "b");

        return switch (request.name()) {
            case "add" -> String.valueOf(calculator.add(a, b));
            case "multiply" -> String.valueOf(calculator.multiply(a, b));
            default -> "Unknown tool";
        };
    }

    private static double extractNumber(String json, String field) {
        String pattern = "\"" + field + "\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) return 0;

        int colonIdx = json.indexOf(":", idx);
        int endIdx = json.indexOf(",", colonIdx);
        if (endIdx == -1) endIdx = json.indexOf("}", colonIdx);

        return Double.parseDouble(json.substring(colonIdx + 1, endIdx).trim());
    }

    static class Calculator {

        @Tool("Adds two numbers")
        public double add(double a, double b) {
            return a + b;
        }

        @Tool("Multiplies two numbers")
        public double multiply(double a, double b) {
            return a * b;
        }
    }
}