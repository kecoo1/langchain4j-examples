import dev.langchain4j.agent.tool.*;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.mistralai.MistralAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.tool.DefaultToolExecutor;
import dev.langchain4j.service.tool.ToolExecutor;

import java.util.*;

import static dev.langchain4j.data.message.UserMessage.userMessage;
import static dev.langchain4j.model.mistralai.MistralAiChatModelName.MISTRAL_LARGE_LATEST;
import static java.util.stream.Collectors.toList;


public class MistralAiFunctionCallingExamples {

    static class Payment_Data_From_AiServices {

        static ChatModel mistralAiModel = MistralAiChatModel.builder()
                .apiKey(System.getenv("MISTRAL_AI_API_KEY")) // 请使用您自己的 Mistral AI API 密钥
                .modelName(MISTRAL_LARGE_LATEST)
                .build();

        interface Assistant {
            @SystemMessage({
                    "You are a payment transaction support agent.",
                    "You MUST use the payment transaction tool to search the payment transaction data.",
                    "If there a date convert it in a human readable format."
            })
            String chat(String userMessage);
        }

        public static void main(String[] args) {
            // 第一步：用户指定工具和查询
            // 用户定义聊天中需要使用的所有工具
            // 本示例使用 Payment_Transaction_Tool，其中定义了两个函数作为我们的两个工具
            // 用户定义聊天中使用的查询
            String userMessage = "What is the status and the payment date of transaction T1005?";

            // 第二步：用户向代理提问，AiServices 调用函数
            Assistant agent = AiServices.builder(Assistant.class)
                    .chatModel(mistralAiModel)
                    .tools(paymentTool)
                    .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                    .build();

            // 第三步：用户从代理获取最终响应
            String answer = agent.chat(userMessage);
            System.out.println(answer); //According to the payment transaction tool, the payment status of transaction T1005 is Pending and the payment date is 2021-10-08.
        }

    }

    static class Payment_Data_From_Manual_Configuration {

        static ChatModel mistralAiModel = MistralAiChatModel.builder()
                .apiKey(System.getenv("MISTRAL_AI_API_KEY")) // 请使用你自己的 Mistral AI API 密钥
                .modelName(MISTRAL_LARGE_LATEST)
                .logRequests(true)
                .logResponses(true)
                .build();

        public static void main(String[] args) throws Exception {
            // 此样本检索支付状态，如下面的 Mistral AI 教程所示：https://docs.mistral.ai/guides/function-calling/

            // 第一步：用户指定工具和查询
            // 工具
            Payment_Transaction_Tool paymentTool = Payment_Transaction_Tool.build();
            List<ToolSpecification> tools = ToolSpecifications.toolSpecificationsFrom(paymentTool);
            // 用户查询
            List<ChatMessage> chatMessages = new ArrayList<>();
            UserMessage userMessage = userMessage("What is the status of transaction T1005?");
            chatMessages.add(userMessage);

            // 第二步：模型生成函数参数
            // tool_choice：默认设置为 "auto"。
            ChatRequest chatRequest = ChatRequest.builder()
                    .messages(chatMessages)
                    .parameters(ChatRequestParameters.builder()
                            .toolSpecifications(tools)
                            .build())
                    .build();
            AiMessage aiMessage = mistralAiModel.chat(chatRequest).aiMessage();
            aiMessage.toolExecutionRequests().forEach(toolSpec -> {             // 返回所有工具以回答用户查询
                System.out.println("Function name: " + toolSpec.name());
                System.out.println("Function args:" + toolSpec.arguments());
            });
            chatMessages.add(aiMessage);

            // 第三步：用户执行函数以获取工具结果
            // 工具执行结果变为工具用户消息（ToolExecutionResultMessage）。
            List<ToolExecutionResultMessage> toolExecutionResultMessages = toolExecutor(paymentTool, aiMessage.toolExecutionRequests());
            chatMessages.addAll(toolExecutionResultMessages);

            // 第四步：模型生成最终响应
            AiMessage finalResponse = mistralAiModel.chat(chatMessages).aiMessage();
            System.out.println(finalResponse.text()); //According to the payment data, the payment status of transaction T1005 is Pending.
        }

        private static List<ToolExecutionResultMessage> toolExecutor(
                Object objectWithTools,
                List<ToolExecutionRequest> toolExecutionRequests) throws Exception {
            String memoryId = UUID.randomUUID().toString();
            return toolExecutionRequests.stream()
                    .map(request -> {
                        try {
                            ToolExecutor toolExecutor = new DefaultToolExecutor(objectWithTools,
                                    objectWithTools.getClass().getDeclaredMethod(request.name(),
                                            String.class));
                            return ToolExecutionResultMessage.from(request, toolExecutor.execute(request, memoryId));
                        } catch (NoSuchMethodException e) {
                            System.err.println("找不到该工具: " + request.name());
                        }
                        return null;
                    })
                    .collect(toList());
        }
    }

    static class Payment_Transaction_Tool {
        static Payment_Transaction_Tool build() {
            return new Payment_Transaction_Tool();
        }

        // 由 mistral 模型执行的获取支付状态的工具
        @Tool("Get payment status of a transaction") // 函数描述
        static String retrievePaymentStatus(@P("Transaction id to search payment data") String transactionId) {
            return getPaymentDataField(transactionId, "payment_status");
        }

        // 由 mistral 模型执行的获取支付日期的工具
        @Tool("Get payment date of a transaction") // 函数描述
        static String retrievePaymentDate(@P("Transaction id to search payment data") String transactionId) {
            return getPaymentDataField(transactionId, "payment_date");
        }

        private static Map<String, List<String>> getPaymentData() {
            Map<String, List<String>> data = new HashMap<>();
            data.put("transaction_id", Arrays.asList("T1001", "T1002", "T1003", "T1004", "T1005"));
            data.put("customer_id", Arrays.asList("C001", "C002", "C003", "C002", "C001"));
            data.put("payment_amount", Arrays.asList("125.50", "89.99", "120.00", "54.30", "210.20"));
            data.put("payment_date", Arrays.asList("2021-10-05", "2021-10-06", "2021-10-07", "2021-10-05", "2021-10-08"));
            data.put("payment_status", Arrays.asList("Paid", "Unpaid", "Paid", "Paid", "Pending"));
            return data;
        }

        private static String getPaymentDataField(String transactionId, String data) {
            List<String> transactionIds = getPaymentData().get("transaction_id");
            List<String> paymentData = getPaymentData().get(data);

            int index = transactionIds.indexOf(transactionId);
            if (index != -1) {
                return paymentData.get(index);
            } else {
                return "Transaction ID not found";
            }
        }
    }
}
