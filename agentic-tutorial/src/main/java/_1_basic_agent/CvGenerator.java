package _1_basic_agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CvGenerator {
    @UserMessage("""
            以下是我的个人经历和职业轨迹信息，
            请将其整理成一份整洁、完整的简历（请用中文输出）。
            不要编造事实，不要遗漏技能或经验。
            这份简历后续还会优化，现在先确保内容完整。
            只输出简历内容，不要其他文字。
            我的经历：{{lifeStory}}
            """)
    @Agent("根据用户提供的信息生成一份整洁的简历")
    String generateCv(@V("lifeStory") String userInfo);
}
