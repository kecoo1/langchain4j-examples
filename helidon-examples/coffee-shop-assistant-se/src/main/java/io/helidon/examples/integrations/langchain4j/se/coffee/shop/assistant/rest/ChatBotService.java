package io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.rest;

import io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.ai.ChatAiService;
import io.helidon.service.registry.Service;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;

/**
 * 用于与AI助手交互的HTTP服务。
 *
 * 该服务暴露一个REST端点，允许客户端向AI助手发送聊天查询并接收响应。
 */
@Service.Singleton
public class ChatBotService implements HttpService {

    private final ChatAiService chatAiService;

    /**
     * 构造一个{@code ChatBotService}实例。
     *
     * @param chatAiService 负责处理聊天查询的AI助手服务
     */
    @Service.Inject
    public ChatBotService(ChatAiService chatAiService) {
        this.chatAiService = chatAiService;
    }

    @Override
    public void routing(HttpRules httpRules) {
        httpRules.get("/chat", this::chatWithAssistant);
    }

    /**
     * 处理来自客户端的聊天请求。
     *
     * 该方法从请求查询参数中提取用户的问题，
     * 将其转发给AI助手，并返回AI生成的响应。
     * 如果未提供问题，则默认使用"Hello"。
     *
     * @param req 包含查询参数的服务器请求
     * @param res 用于返回AI助手回答的服务器响应
     */
    private void chatWithAssistant(ServerRequest req, ServerResponse res) {
        var question = req.query().first("question").orElse("Hello");
        var answer = chatAiService.chat(question);
        res.send(answer);
    }
}
