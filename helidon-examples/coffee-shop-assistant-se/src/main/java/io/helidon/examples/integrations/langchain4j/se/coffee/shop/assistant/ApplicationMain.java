package io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant;

import io.helidon.common.config.Config;
import io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.ai.MenuItemsIngestor;
import io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.rest.ChatBotService;
import io.helidon.logging.common.LogConfig;
import io.helidon.service.registry.Services;
import io.helidon.webserver.WebServer;

/**
 * 咖啡店助手应用程序。
 */
public class ApplicationMain {

    /**
     * 无法实例化。
     */
    private ApplicationMain() {
    }

    /**
     * 应用程序主入口点。
     *
     * @param args 命令行参数。
     */
    public static void main(String[] args) {
        // 确保在第一时间启用日志记录
        LogConfig.configureRuntime();

        var config = Services.get(Config.class);

        // 初始化嵌入存储
        Services.get(MenuItemsIngestor.class)
                .ingest();

        WebServer.builder()
                .config(config.get("server"))
                .routing(routing -> routing.register("/", Services.get(ChatBotService.class)))
                .build()
                .start();
    }
}
