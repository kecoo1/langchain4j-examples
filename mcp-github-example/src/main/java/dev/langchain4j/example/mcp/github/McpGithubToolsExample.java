package dev.langchain4j.example.mcp.github;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolProvider;

import java.util.List;

public class McpGithubToolsExample {

    /**
     * 此示例使用了 GitHub MCP 服务器来展示如何
     * 使用 LLM 来总结公共 GitHub 仓库的最新提交。
     * 由于是公共仓库（本例中使用 LangChain4j 仓库），你不需要任何
     * 身份验证即可访问数据。
     * <p>
     * 运行此示例需要在你的机器上安装 Docker，
     * 因为它会通过 Docker 将 GitHub MCP Server 作为子进程生成：
     * `docker run -i mcp/git`。
     * <p>
     * 你首先需要构建位于 `mcp/git` 的 GitHub MCP Server 的 Docker 镜像。
     * 请参阅 https://github.com/modelcontextprotocol/servers/tree/main/src/git 来构建镜像。
     * <p>
     * 与 GitHub MCP 服务器的通信直接通过 stdin/stdout 完成。
     */
    public static void main(String[] args) throws Exception {

        ChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-4o-mini")
                .logRequests(true)
                .logResponses(true)
                .build();

        McpTransport transport = new StdioMcpTransport.Builder()
                .command(List.of("/usr/local/bin/docker", "run", "-e", "GITHUB_PERSONAL_ACCESS_TOKEN", "-i", "mcp/git"))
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
            String response = bot.chat("Summarize the last 3 commits of the LangChain4j GitHub repository");
            System.out.println("RESPONSE: " + response);
        } finally {
            mcpClient.close();
        }
    }
}
