package io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.ai;

import java.util.logging.Logger;

import io.helidon.common.config.Config;
import io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.data.MenuItem;
import io.helidon.examples.integrations.langchain4j.se.coffee.shop.assistant.data.MenuItemsService;
import io.helidon.service.registry.Service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;

/**
 * 一个简单的数据导入器，用于将菜单项填充到嵌入存储中。
 *
 * 该服务从JSON文件中读取菜单项，将其转换为基于文本的表示形式，
 * 使用{@link EmbeddingModel}生成嵌入向量，并将其存储到指定的{@link EmbeddingStore}中。
 */
@Service.Singleton
public class MenuItemsIngestor {
    private static final Logger LOGGER = Logger.getLogger(MenuItemsIngestor.class.getName());

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final MenuItemsService menuItemsService;

    /**
     * 构造一个{@code MenuItemsIngestor}实例。
     *
     * @param config            应用程序配置
     * @param embeddingStore    存储生成的嵌入向量的嵌入存储
     * @param embeddingModel    用于生成嵌入向量的嵌入模型
     * @param menuItemsService  用于从JSON文件获取菜单项的服务
     */
    @Service.Inject
    MenuItemsIngestor(Config config,
                      @Service.Named("EmbeddingStore") EmbeddingStore<TextSegment> embeddingStore,
                      EmbeddingModel embeddingModel,
                      MenuItemsService menuItemsService) {
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
        this.menuItemsService = menuItemsService;
    }

    /**
     * 通过处理菜单项来初始化嵌入存储。
     *
     * 该方法获取菜单项，将其转换为文本表示形式，
     * 使用提供的嵌入模型生成嵌入向量，并将其存储到嵌入存储中。
     */
    public void ingest() {
        // 使用给定的嵌入模型和嵌入存储创建导入器
        var ingestor = EmbeddingStoreIngestor.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        // 从JSON文件读取菜单项
        var menuItems = menuItemsService.getMenuItems();

        // 创建菜单项的文本表示
        var documents = menuItems.stream()
                .map(this::generateDocument)
                .toList();

        // 将文档提供给导入器以创建嵌入并存储到嵌入存储中
        ingestor.ingest(documents);

        LOGGER.info("Ingested menu items: " + documents.size());
    }

    /**
     * 将{@link MenuItem}转换为基于文本的文档以便生成嵌入。
     *
     * @param item 要转换的菜单项
     * @return 包含格式化文本表示的{@link Document}
     */
    private Document generateDocument(MenuItem item) {
        var str = String.format(
                "%s: %s. Category: %s. Price: $%.2f. Tags: %s. Add-ons: %s.",
                item.getName(),
                item.getDescription(),
                item.getCategory(),
                item.getPrice(),
                String.join(", ", item.getTags()),
                String.join(", ", item.getAddOns())
        );

        return Document.from(str);
    }
}
