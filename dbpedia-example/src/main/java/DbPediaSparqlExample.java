import org.apache.jena.query.Query;
import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QueryExecutionFactory;
import org.apache.jena.query.QueryFactory;
import org.apache.jena.query.ResultSet;
import org.apache.jena.query.ResultSetFormatter;

import dev.langchain4j.model.azure.AzureOpenAiChatModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DbPediaSparqlExample 类是一个单例，提供针对 DBpedia SPARQL 端点执行 SPARQL 查询的方法。
 * 它还集成了 Azure OpenAI 模型，用于提取主题并基于文本数据生成答案。
 * 该类包含创建和执行 SPARQL 查询以及处理结果的方法。
 */
public class DbPediaSparqlExample {

    // 用于记录调试和信息消息的日志记录器
    private static final Logger logger = Logger.getLogger(DbPediaSparqlExample.class.getName());

    // 类的单例实例，在类加载时初始化
    private static final DbPediaSparqlExample instance = new DbPediaSparqlExample();

    // 私有构造函数，防止外部实例化
    private DbPediaSparqlExample() {
        // 初始化日志记录器或其他配置（如有必要）
    }

    // 访问单例实例的静态方法
    public static DbPediaSparqlExample getInstance() {
        return instance;
    }

    /**
     * 构建用于从 DBpedia 检索指定主题摘要的 SPARQL 查询字符串。
     *
     * @param subject 要在 DBpedia 中查询的主题（例如，人物或实体）。
     * @return SPARQL 查询字符串。
     */
    private String extractAbstractSparqlQuery(String subject) {
        // 使用 StringBuilder 构建 SPARQL 查询字符串
        StringBuilder queryString = new StringBuilder()
            .append("PREFIX dbo: <http://dbpedia.org/ontology/> \n")
            .append("PREFIX dbr: <http://dbpedia.org/resource/> \n")
            .append("PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#> \n")
            .append("\n")
            .append("SELECT ?abstract\n")
            .append("WHERE {\n")
            .append("  dbr:").append(subject).append(" dbo:abstract ?abstract .\n")
            .append("  FILTER (lang(?abstract) = \"en\")\n")
            .append("}\n");
        return queryString.toString();
    }

    /**
     * 针对 DBpedia SPARQL 端点执行 SPARQL 查询。
     *
     * @param queryString 要执行的 SPARQL 查询。
     * @return 查询结果字符串，如果未找到结果则返回一条消息。
     */
    public String executeSparqlQuery(String queryString) {
        // 创建 SPARQL 查询对象
        Query query = QueryFactory.create(queryString);
        // 使用 try-with-resources 确保 QueryExecution 在使用后关闭
        try (QueryExecution qexec = QueryExecutionFactory.sparqlService("http://dbpedia.org/sparql", query)) {
            // 执行查询并获取结果
            ResultSet results = qexec.execSelect();
            // 检查是否有结果
            if (results.hasNext()) {
                // 将结果格式化为可读的字符串格式
                return ResultSetFormatter.asText(results);
            } else {
                logger.info("No results found.");
            }
        } catch (Exception e) {
            // 记录查询执行期间发生的任何错误
            logger.log(Level.SEVERE, "Error executing query: " + e.getMessage(), e);
        }
        // 如果未找到结果则返回一条消息
        return "No results found.";
    }

    /**
     * main 方法是应用程序的入口点。
     * 它执行以下任务：
     * 1. 获取 DbPediaSparqlExample 和 AzureOpenAIConfig 的单例实例。
     * 2. 验证 Azure OpenAI 配置。
     * 3. 创建并配置 AzureOpenAiChatModel 实例。
     * 4. 使用 Azure OpenAI 模型从给定问题中提取主题。
     * 5. 执行 SPARQL 查询以从 DBpedia 检索所提取主题的摘要。
     * 6. 使用主题、摘要和 Azure OpenAI 模型生成问题的答案。
     * 7. 记录已识别的主题、检索到的摘要和生成的答案。
     *
     * @param args 命令行参数（在此实现中未使用）。
     * @throws IOException 如果发生 I/O 错误。
     */
    public static void main(String[] args) throws IOException {
        // 获取 DbPediaSparqlExample 的单例实例
        DbPediaSparqlExample dbpedia = DbPediaSparqlExample.getInstance();
        // 获取 AzureOpenAIConfig 的单例实例
        AzureOpenAIConfig config = AzureOpenAIConfig.getInstance();

        // 继续之前检查配置
        if (config == null || config.getApiKey() == null || config.getEndpoint() == null || config.getDeploymentName() == null) {
            logger.severe("Azure OpenAI configuration is incomplete.");
            return;
        }

        // 使用必要的配置创建 AzureOpenAiChatModel 实例
        AzureOpenAiChatModel model = AzureOpenAiChatModel.builder()
            .apiKey(config.getApiKey())
            .endpoint(config.getEndpoint())
            .deploymentName(config.getDeploymentName())
            .temperature(0.3)
            .logRequestsAndResponses(true)
            .build();

        // 将由模型处理的问题
        String question = "How many years did Napoleon live?";

        // 使用 Azure OpenAI 模型提取问题主题
        String theSubject = extractSubject(model, question);
        logger.info("Identified subject: " + theSubject);

        // 从 DBpedia 检索所提取主题的摘要
        String theAbstract = dbpedia.executeSparqlQuery(dbpedia.extractAbstractSparqlQuery(theSubject));
        logger.info("Abstract for the subject: " + theAbstract);

        // 基于摘要和主题生成问题的答案
        String theAnswer = generateAnswer(model, theSubject, theAbstract, question);
        logger.info("Answer to the question: " + theAnswer);
        logger.info("Done!");
        System.exit(0);
    }

    /**
     * 使用 Azure OpenAI 模型从给定问题中提取主题。
     *
     * @param model    用于处理的 AzureOpenAiChatModel。
     * @param question 需要提取主题的问题。
     * @return 提取的主题字符串。
     */
    private static String extractSubject(AzureOpenAiChatModel model, String question) {
        // 创建提示模板以指导模型如何提取主题
        PromptTemplate extractSubjectPromptTemplate = PromptTemplate.from(
            "As an expert in the Semantic Web, RDF/RDFS and SPARQL syntaxes:\n"
            + "Question:\n"
            + "In a subject/predicate/object structure, extract the subject of this phrase {{question}}\n"
            + "Just return the subject, no comment, no extra information, ex.: a_subject"
        );
        // 创建用于保存要传递给提示模板的变量的映射
        Map<String, Object> variables = new HashMap<>();
        variables.put("question", question);
        // 将变量应用到提示模板
        Prompt prompt = extractSubjectPromptTemplate.apply(variables);
        // 使用 Azure OpenAI 模型生成并返回主题
        return model.chat(prompt.text());
    }

    /**
     * 使用 Azure OpenAI 模型、主题和摘要文本生成问题的答案。
     *
     * @param model        用于处理的 AzureOpenAiChatModel。
     * @param subject      从问题中识别的主题。
     * @param abstractText 从 DBpedia 检索到的主题摘要文本。
     * @param question     需要回答的问题。
     * @return 生成的答案字符串。
     */
    private static String generateAnswer(AzureOpenAiChatModel model, String subject, String abstractText, String question) {
        // 创建提示模板以指导模型如何生成答案
        PromptTemplate extractAnswerPromptTemplate = PromptTemplate.from(
            "As an expert in text understanding\n"
            + "Here is a text about \"{{aSubject}}\"\n"
            + "<text begin>\n"
            + "{{theText}}\n"
            + "<text end>\n"
            + "now answers the following question in a professional manner:\n"
            + "<text begin>\n"
            + "{{question}}\n"
            + "<text end>\n"
        );
        // 创建用于保存要传递给提示模板的变量的映射
        Map<String, Object> variables = new HashMap<>();
        variables.put("aSubject", subject);
        variables.put("theText", abstractText);
        variables.put("question", question);
        // 将变量应用到提示模板
        Prompt prompt = extractAnswerPromptTemplate.apply(variables);
        // 使用 Azure OpenAI 模型生成并返回答案
        return model.chat(prompt.text());
    }
}
