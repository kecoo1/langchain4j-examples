package io.helidon.examples.integrations.langchain4j.mp.coffee.shop.assistant.data;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * 用于管理和从JSON文件中获取菜单项的服务。
 *
 * 该服务从通过应用程序配置指定的JSON文件路径加载菜单项。
 */
@ApplicationScoped
public class MenuItemsService {
    private final Path jsonPath;

    /**
     * 构造一个{@code MenuItemsService}实例。
     *
     * @param jsonPath 菜单项JSON文件的路径，从配置注入
     */
    @Inject
    MenuItemsService(@ConfigProperty(name = "app.menu-items") String jsonPath) {
        this.jsonPath = Path.of(jsonPath);
    }

    /**
     * 从JSON文件中获取菜单项列表。
     *
     * @return {@link MenuItem}对象的列表
     * @throws RuntimeException 如果读取或解析文件时发生错误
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
