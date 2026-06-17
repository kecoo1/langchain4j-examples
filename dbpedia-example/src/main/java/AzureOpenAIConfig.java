/**
 * AzureOpenAIConfig.java
 *
 * 此类用于读取和解析 Azure OpenAI 服务的 JSON 配置文件。
 * 配置文件包含诸如 API 密钥、服务端点
 * 和部署名称等关键信息。此类提取这些详细信息并提供静态 getter 方法以供
 * 访问。文件路径在运行时使用用户的主目录和环境变量指定。
 *
 * 此类实现了单例模式，以确保在应用程序生命周期内只创建一个实例。
 *
 * JSON 配置文件示例（$HOME/.azureopenapi/key.json）：
 * {
 *     "AZURE_OPENAI_KEY": "28...96",
 *     "AZURE_OPENAI_ENDPOINT": "https://YOUR-ENDPOINT.openai.azure.com/",
 *     "AZURE_OPENAI_DEPLOYMENT_NAME": "gpt-4o"
 * }
 *
 * 用法：
 * - JSON 配置文件的文件路径使用 HOME 环境变量构建。
 * - JSON 文件应包含以下键：AZURE_OPENAI_KEY、AZURE_OPENAI_ENDPOINT 和
 *   AZURE_OPENAI_DEPLOYMENT_NAME。
 * - 提取的值可通过对应的静态 getter 方法访问。
 *
 * 作者：Michel Héon
 * 日期：2024-08-22
 */

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.tinylog.Logger;
import org.tinylog.configuration.Configuration;

import java.io.File;
import java.io.IOException;

public class AzureOpenAIConfig {

    private static AzureOpenAIConfig instance;
    private String apiKey;
    private String endpoint;
    private String deploymentName;

    // 私有构造函数，防止从其他类实例化
    private AzureOpenAIConfig(String filePath) throws IOException {
        // 以编程方式将日志级别设置为 INFO
        Configuration.set("level", "info");

        // 记录信息性消息
        Logger.info("Initializing AzureOpenAIConfig with file path: {}", filePath);
        // 读取并解析 JSON 配置文件
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(new File(filePath));

        // 提取各个属性的值
        this.apiKey = jsonNode.get("AZURE_OPENAI_KEY").asText();
        this.endpoint = jsonNode.get("AZURE_OPENAI_ENDPOINT").asText();
        this.deploymentName = jsonNode.get("AZURE_OPENAI_DEPLOYMENT_NAME").asText();
    }

    // 获取类的唯一实例的方法（单例模式）
    public static AzureOpenAIConfig getInstance() throws IOException {
        if (instance == null) {
            // 使用 HOME 环境变量构建文件路径
            String filePath = System.getenv("HOME") + "/.azureopenapi/key.json";
            instance = new AzureOpenAIConfig(filePath);
        }
        return instance;
    }

    // 每个属性的静态 getter 方法
    public String getApiKey() {
        return apiKey;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getDeploymentName() {
        return deploymentName;
    }

    public static void main(String[] args) {
        try {
            // 获取 AzureOpenAIConfig 的唯一实例
            AzureOpenAIConfig config = AzureOpenAIConfig.getInstance();

            // 使用示例
            System.out.println("API Key: " + config.getApiKey());
            System.out.println("Endpoint: " + config.getEndpoint());
            System.out.println("Deployment Name: " + config.getDeploymentName());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
