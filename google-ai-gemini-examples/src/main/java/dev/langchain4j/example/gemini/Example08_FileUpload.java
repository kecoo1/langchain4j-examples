package dev.langchain4j.example.gemini;

import dev.langchain4j.data.message.PdfFileContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GeminiFiles;
import dev.langchain4j.model.googleai.GeminiFiles.GeminiFile;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

import java.nio.file.Path;

/**
 * 演示使用 Google AI Gemini 上传文件并在聊天请求中使用。
 *
 * <p>本示例展示如何：
 * <ul>
 *   <li>使用 {@link GeminiFiles} API 上传文件</li>
 *   <li>通过 URI 在聊天请求中引用上传的文件</li>
 *   <li>将文件内容与文本提示结合进行多模态交互</li>
 *   <li>使用后清理删除文件</li>
 * </ul>
 *
 * <p>此模式适用于处理大文件或在多个聊天请求中重复使用同一文件，
 * 而无需重新上传。
 *
 * <p>需要设置 {@code GOOGLE_AI_GEMINI_API_KEY} 环境变量。
 */
public class Example08_FileUpload {

    public static void main(String[] args) throws Exception {
        String apiKey = System.getenv("GOOGLE_AI_GEMINI_API_KEY");

        GeminiFiles geminiFiles = GeminiFiles.builder()
                .apiKey(apiKey)
                .build();

        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-2.5-flash-lite")
                .logRequestsAndResponses(true)
                .build();

        // 创建一个示例文本文件用于上传
        var file = Path.of(Example08_FileUpload.class.getClassLoader().getResource("q4-planning.pdf").toURI());

        GeminiFile uploadedFile = null;
        try {
            // 上传文件
            System.out.println("Uploading file...");
            uploadedFile = geminiFiles.uploadFile(file, "meeting-notes.txt");

            // 等待处理完成
            while (uploadedFile.isProcessing()) {
                Thread.sleep(500);
                uploadedFile = geminiFiles.getMetadata(uploadedFile.name());
            }

            if (uploadedFile.isFailed()) {
                System.err.println("File processing failed!");
                return;
            }

            System.out.println("File uploaded successfully: " + uploadedFile.uri());

            // 在聊天请求中使用上传的文件
            UserMessage userMessage = UserMessage.from(
                    PdfFileContent.from(uploadedFile.uri()),
                    TextContent.from("Summarize this document and list the action items with their owners.")
            );

            System.out.println("\nAsking Gemini to analyze the uploaded file...\n");

            ChatResponse response = model.chat(userMessage);

            System.out.println("Response:");
            System.out.println(response.aiMessage().text());

        } finally {
            // 清理：删除上传的文件和本地临时文件
            if (uploadedFile != null) {
                geminiFiles.deleteFile(uploadedFile.name());
                System.out.println("\nUploaded file deleted.");
            }
        }
    }
}