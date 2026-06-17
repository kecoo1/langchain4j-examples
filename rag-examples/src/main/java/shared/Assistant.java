package shared;

/**
 * 这是一个"AI服务"。它是一个具有AI能力/特性的Java服务。
 * 它可以像任何其他服务一样集成到你的代码中，充当bean，并且可以为了测试而进行模拟。
 * 目标是以最小的摩擦将AI功能无缝集成到你（现有）的代码库中。
 * 它在概念上类似于Spring Data JPA或Retrofit。
 * 你定义一个接口，并可选地用注解自定义它。
 * 然后LangChain4j使用代理和反射为该接口提供实现。
 * 这种方法抽象了所有复杂性和样板代码。
 * 因此你无需处理模型、消息、记忆、RAG组件、工具、输出解析器等。
 * 但别担心，它非常灵活和可配置，因此你可以根据特定用例进行调整。
 * <br>
 * 更多信息请访问：https://docs.langchain4j.dev/tutorials/ai-services
 */
public interface Assistant {

    String answer(String query);
}