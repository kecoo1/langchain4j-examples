package dev.langchain4j.example.mcp;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolProvider;

import java.io.File;
import java.util.List;

public class McpToolsExampleOverStdio {

    // 我们将让 AI 读取此文件的内容
    public static final String FILE_TO_BE_READ = "src/main/resources/file.txt";

    /**
     * 此示例使用了 `server-filesystem` MCP 服务器来展示如何
     * 允许 LLM 与本地文件系统交互。
     * <p>
     * 运行此示例需要在你的机器上安装 npm，
     * 因为它会通过 npm 将 `server-filesystem` 作为子进程生成：
     * `npm exec @modelcontextprotocol/server-filesystem@0.6.2`。
     * <p>
     * 当然，随时可以用任何其他 MCP 服务器替换该服务器。
     * <p>
     * 与服务器的通信直接通过 stdin/stdout 完成。
     * <p>
     * 重要提示：执行时，请确保工作目录等于
     * 项目的根目录（`langchain4j-examples/mcp-example`），否则程序将无法找到
     * 要读取的正确文件。如果你从其他目录工作，
     * 请调整 main 方法中 StdioMcpTransport.Builder() 用法内的路径。
     */
    public static void main(String[] args) throws Exception {

        ChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-4o-mini")
//                .logRequests(true)
//                .logResponses(true)
                .build();

        McpTransport transport = new StdioMcpTransport.Builder()
                .command(List.of("/usr/bin/npm", "exec",
                        "@modelcontextprotocol/server-filesystem@0.6.2",
                        // 服务器允许交互的目录
                        new File("src/main/resources").getAbsolutePath()
                ))
                .logEvents(true)
                .build();

        McpClient mcpClient = new DefaultMcpClient.Builder()
                .transport(transport)
                .build();

        ToolProvider toolProvider = McpToolProvider.builder()
                .mcpClients(List.of(mcpClient))
                .build();

        Bot bot = AiServices.builder(Bot.class)
                .chatModel(model)
                .toolProvider(toolProvider)
                .build();

        try {
            File file = new File(FILE_TO_BE_READ);
            String response = bot.chat("Read the contents of the file " + file.getAbsolutePath());
            System.out.println("RESPONSE: " + response);
        } finally {
            mcpClient.close();
        }
    }
}
