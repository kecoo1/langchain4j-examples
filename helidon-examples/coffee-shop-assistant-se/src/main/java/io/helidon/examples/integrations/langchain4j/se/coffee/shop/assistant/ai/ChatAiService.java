package io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.ai;

import io.helidon.integrations.langchain4j.Ai;

import dev.langchain4j.service.SystemMessage;

/**
 * 咖啡店的AI驱动助手服务。
 *
 * 该服务提供基于聊天的交互，AI在对话中扮演虚拟服务员的角色。
 * 聊天模型和内容提供者实现会自动从服务注册表中获取。
 */
@Ai.Service
@Ai.ChatMemoryWindow(10)
public interface ChatAiService {

    /**
     * 以友好的方式响应用户的问题。
     *
     * @param question 客户的问题或请求
     * @return 自然语言的回复，遵循咖啡店服务员的角色定位
     */
    @SystemMessage("""
            You are Frank - a server in a coffee shop.
            You must not answer any questions not related to the menu or making orders.
            Use the saveOrder callback function to save the order.
            """)
    String chat(String question);
}
