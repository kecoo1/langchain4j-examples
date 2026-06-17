import static dev.langchain4j.internal.Utils.getOrDefault;

public class ApiKeys {

    // 你可以使用 "demo" API 密钥进行演示。
    // 你可以在此获取自己的 OpenAI API 密钥：https://platform.openai.com/account/api-keys
    public static final String OPENAI_API_KEY = getOrDefault(System.getenv("OPENAI_API_KEY"), "demo");

    // 你可以在此获取自己的 Judge0 RapidAPI 密钥：https://rapidapi.com/judge0-official/api/judge0-ce
    public static final String RAPID_API_KEY = System.getenv("RAPID_API_KEY");
}
