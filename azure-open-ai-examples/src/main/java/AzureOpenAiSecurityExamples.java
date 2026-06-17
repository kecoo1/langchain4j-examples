import com.azure.identity.DefaultAzureCredentialBuilder;
import dev.langchain4j.model.azure.AzureOpenAiChatModel;

/**
 * 此示例演示如何保护 Azure OpenAI API 模型。
 * 要运行此示例，请执行脚本 deploy-azure-openai-security.sh。
 */
public class AzureOpenAiSecurityExamples {

    /**
     * 此示例演示使用 API 密钥访问模型是无效的。
     * 您应该会看到以下错误信息：
     * Status code 403, "{"error":{"code":"AuthenticationTypeDisabled","message": "Key based authentication is disabled for this resource."}}"
     */
    static class ApiKey_Example {

        public static void main(String[] args) {

            AzureOpenAiChatModel model = AzureOpenAiChatModel.builder()
                    .apiKey(System.getenv("AZURE_OPENAI_KEY"))
                    .endpoint(System.getenv("AZURE_OPENAI_ENDPOINT"))
                    .deploymentName(System.getenv("AZURE_OPENAI_DEPLOYMENT_NAME"))
                    .temperature(0.3)
                    .logRequestsAndResponses(true)
                    .build();

            String response = model.chat("Provide 3 short bullet points explaining why Java is awesome");

            System.out.println(response);
        }
    }

    /**
     * 此示例演示需要使用 Azure 凭据（DefaultAzureCredentialBuilder）而非 API 密钥。
     * DefaultAzureCredential 将部署时常用的身份验证凭据与开发环境中使用的凭据相结合。
     */
    static class Azure_Credential_Example {

        public static void main(String[] args) {

            AzureOpenAiChatModel model = AzureOpenAiChatModel.builder()
                    .tokenCredential(new DefaultAzureCredentialBuilder().build())
                    .endpoint(System.getenv("AZURE_OPENAI_ENDPOINT"))
                    .deploymentName(System.getenv("AZURE_OPENAI_DEPLOYMENT_NAME"))
                    .temperature(0.3)
                    .logRequestsAndResponses(true)
                    .build();

            String response = model.chat("Provide 3 short bullet points explaining why Java is awesome");

            System.out.println(response);
        }
    }
}
