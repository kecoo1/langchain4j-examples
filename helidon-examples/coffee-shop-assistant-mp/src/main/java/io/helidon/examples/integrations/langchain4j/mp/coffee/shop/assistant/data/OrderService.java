package io.helidon.examples.integrations.langchain4j.mp.coffee.shop.assistant.data;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import io.helidon.integrations.langchain4j.Ai;

import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * 用于管理和处理客户订单的服务。
 *
 * 该服务包含供语言学习模型（LLM）调用的回调函数。
 * 它提供保存订单、记录订单详情和生成用于跟踪的唯一订单ID的功能。
 */
@Ai.Tool
@ApplicationScoped
public class OrderService {
    private static final Logger LOGGER = Logger.getLogger(OrderService.class.getName());

    /**
     * 保存新订单并返回唯一的订单ID。
     *
     * 该方法记录订单详情并生成用于跟踪的唯一标识符。
     * 设计为由LLM调用。
     *
     * @param orderItems 键为菜单项名称、对应值为价格的映射
     * @return 新生成的唯一订单ID
     */
    @Tool("Saves the order represented by a map there key is a menu item name and value is its price. Returns new order id.")
    public String saveOrder(Map<String, BigDecimal> orderItems) {
        StringBuilder msg = new StringBuilder("\n** New Order **\n");

        var orderId = UUID.randomUUID();
        msg.append("Order id: ").append(orderId).append("\n");
        for (var entry : orderItems.entrySet()) {
            msg.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        LOGGER.info(msg.toString());
        return orderId.toString();
    }
}
