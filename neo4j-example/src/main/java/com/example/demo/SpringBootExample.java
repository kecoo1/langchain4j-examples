package com.example.demo;

import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * 注意：
 * 此示例假定我们有一个 Neo4j 实例，其 Bolt URI 为 bolt://localhost:7687，用户名 'neo4j'，密码 'pass1234'
 * 如 application.properties 中所指定。
 * 如有需要，请更改属性值以指向正在运行的实例。
 * 
 * 添加嵌入
 * curl -X POST localhost:8083/api/embeddings/add -H "Content-Type: text/plain" -d "embeddingTest"
 * 
 * 搜索嵌入
 * curl -X POST localhost:8083/api/embeddings/search -H "Content-Type: text/plain" -d "querySearchTest"
 */
@SpringBootApplication
public class SpringBootExample {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootExample.class, args);
    }

    @Bean
    public AllMiniLmL6V2EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }
    
}
