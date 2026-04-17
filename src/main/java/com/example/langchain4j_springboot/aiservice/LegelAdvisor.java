package com.example.langchain4j_springboot.aiservice;

import com.example.langchain4j_springboot.prompt.Question;
import dev.langchain4j.model.input.structured.StructuredPrompt;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * LegelAdvisor 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 19:07
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,// 手动装配
        chatModel = "openAiChatModel",//  指定模型
        streamingChatModel = "openAiStreamingChatModel",  // 指定模型  流式调用
//        chatMemory = "chatMemory" //会话记录 对象
        chatMemoryProvider = "chatMemoryProvider"  // 获取隔离 会话记录 记忆提供对象
)
public interface LegelAdvisor {
    @SystemMessage("你是一位专业的法律人士，问题和法律无关请回答：抱歉，只支持法律方面的问题")
    String question(Question question);

    @SystemMessage("你是一位专业的法律人士，问题和法律无关请回答：抱歉，只支持法律方面的问题")
    @UserMessage("请回答关于法律的问题{{question}}")
    String questionStr(@V("question") String question);

}
