package com.example.langchain4j_springboot.aiservice;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

/**
 * ConsultanService 类的描述信息
 *
 * @author 12427
 * @since 2025/9/14 17:55
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,// 手动装配
        chatModel = "openAiChatModel",//  指定模型
        streamingChatModel = "openAiStreamingChatModel",  // 指定模型  流式调用
//        chatMemory = "chatMemory" //会话记录 对象
        chatMemoryProvider = "chatMemoryProvider",  // 获取隔离 会话记录 记忆提供对象
        contentRetriever = "contentRetriever", // 向量数据库检索对象
        tools = "reservationTool" // 指定工具
)
//    @AiService // 也可以实现
public interface ConsultantService {
//    用于聊天的方法 message是用户发送的消息
//    public String chat(String message);
//    流式调用
    /**
     *   一个参数默认是  user  消息参数
     */
//    @SystemMessage(fromResource = "system.txt")//指定  客户端
//    public Flux<String> chat(String message);
/**
 *  设置用户 的
 */
//    @UserMessage("你是填报小助手{{it}}")
//    public Flux<String> chat(String message);
//        @UserMessage("你是填报小助手{{msg}}") // 自定义 参数
//        public Flux<String> chat(@V("msg") String message);

    /**
     * 带隔离 的会话记录
     * 多个需要 @message 消息  @MemoryId 来设置
     */
    @SystemMessage(fromResource = "system.txt")//指定  客户端
    @UserMessage("会话id{memoryId},用户消息{message}")
    public Flux<String> chat(@MemoryId String id, @UserMessage String message);
}
