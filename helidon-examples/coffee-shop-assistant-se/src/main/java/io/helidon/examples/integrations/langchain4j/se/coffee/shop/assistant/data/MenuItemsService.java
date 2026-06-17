package io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.data;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import io.helidon.common.config.Config;
import io.helidon.service.registry.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 用于管理和从JSON文件中获取菜单项的服务。
 */
@Service.Singleton
public class MenuItemsService {
    private static final String CONFIG_KEY = "app.menu-items";
    private final Path jsonPath;

    /**
     * 构造一个{@code MenuItemsService}实例。
     *
     * @param config 包含菜单项JSON文件路径的配置
     * @throws IllegalStateException 如果配置键{@code app.menu-items}缺失
     */
    @Service.Inject
    MenuItemsService(Config config) {
        this.jsonPath = config.get(CONFIG_KEY)
                .as(Path.class)
                .orElseThrow(() -> new IllegalStateException(CONFIG_KEY + " is a required configuration key for RAG"));
    }

    /**
     * 从配置的JSON文件中获取菜单项列表。
     *
     * @return {@link MenuItem}对象的列表
     * @throws RuntimeException 如果读取文件时发生错误
     */
    public List<MenuItem> getMenuItems() {
        var objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(jsonPath.toFile(), new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to read menu items from file: " + jsonPath, e);
        }
    }
}
