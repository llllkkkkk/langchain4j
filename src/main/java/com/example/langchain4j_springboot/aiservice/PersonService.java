package com.example.langchain4j_springboot.aiservice;

import com.example.langchain4j_springboot.pojo.Person;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * personService 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 16:33
 *
 * 这是 获取 usermessage 的消息
 */

@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,// 手动装配
        chatModel = "openAiChatModel",//  指定模型
        streamingChatModel = "openAiStreamingChatModel",  // 指定模型  流式调用
//        chatMemory = "chatMemory" //会话记录 对象
        chatMemoryProvider = "chatMemoryProvider"  // 获取隔离 会话记录 记忆提供对象
)
public interface PersonService {
    /**
     *  extract a  提取 固定语法  {{占位符获取消息}} 然后让ai 提取内容
     * */
    @UserMessage("extract a number for {{it}}")
    int toInt(String text);
    @UserMessage("extract a long for {{it}}")
    Integer toInteger(String text);
    @UserMessage("extract a person for {{it}}")
    Person toIntPerson(String text);
}
