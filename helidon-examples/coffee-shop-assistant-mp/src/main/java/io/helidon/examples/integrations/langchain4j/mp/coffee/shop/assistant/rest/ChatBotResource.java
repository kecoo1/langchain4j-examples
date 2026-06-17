package io.helidon.examples.integrations.langchain4j.mp.coffee.shop.assistant.rest;

import io.helidon.examples.integrations.langchain4j.mp.coffee.shop.assistant.ai.ChatAiService;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.metrics.annotation.Counted;

/**
 * 用于与AI驱动聊天机器人交互的REST资源。
 *
 * 该资源为客户端提供端点，用于向AI助手发送聊天查询并接收响应。
 */
@ApplicationScoped
@Path("/")
public class ChatBotResource {

    private final ChatAiService chatAiService;

    /**
     * 构造一个{@code ChatBotResource}实例。
     *
     * @param chatAiService 负责处理聊天查询的AI助手服务
     */
    @Inject
    public ChatBotResource(ChatAiService chatAiService) {
        this.chatAiService = chatAiService;
    }

    /**
     * 通过将用户的问题转发给AI助手来处理聊天请求。
     *
     * 该端点允许客户端以请求参数的形式发送聊天查询并接收基于文本的响应。
     * 请求计数会被跟踪以用于监控。
     *
     * @param question 用户的聊天问题（作为查询参数传递）
     * @return AI助手的纯文本响应
     */
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/chat")
    @Counted
    public String chatWithAssistant(@QueryParam("question") String question) {
        return chatAiService.chat(question);
    }
}
