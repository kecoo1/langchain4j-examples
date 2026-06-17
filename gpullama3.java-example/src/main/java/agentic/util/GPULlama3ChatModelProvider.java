package agentic.util;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.gpullama3.GPULlama3ChatModel;

import java.nio.file.Path;

/**
 * 此类为 {@link GPULlama3ChatModel} 提供 {@link ChatModel} 实例。
 */
public class GPULlama3ChatModelProvider {

    public static ChatModel createChatModel(boolean onGPU) {
        return GPULlama3ChatModel.builder()
                .modelPath(getModelPath())
                .maxTokens(1500)
                .onGPU(onGPU) // 如果为 false，则通过轻量级 llama3.java 实现在 CPU 上运行
                .build();
    }

    private static Path getModelPath() {
        // 读取您的*本地*模型文件的路径。
        String localLLMsPath = System.getenv("LOCAL_LLMS_PATH");

        // 检查环境变量是否已设置
        if (localLLMsPath == null || localLLMsPath.isEmpty()) {
            System.err.println("Error: LOCAL_LLMS_PATH environment variable is not set.");
            System.err.println("Please set this environment variable to the directory containing your local model files.");
            System.exit(1);
        }

        // 更改此模型文件名以选择任意*本地*模型文件。
        // 支持 gguf 格式的 Mistral、Llama3、Phi-3、Qwen2.5 和 Qwen3。
        String modelFile = "beehive-llama-3.2-1b-instruct-fp16.gguf";

        return Path.of(localLLMsPath, modelFile);
    }
}
