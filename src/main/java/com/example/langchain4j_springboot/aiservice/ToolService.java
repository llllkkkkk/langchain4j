package com.example.langchain4j_springboot.aiservice;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

/**
 * Toolservice 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 23:02
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel", // 会话模型
        chatMemoryProvider = "chatMemoryProvider",// 会话存储 ，通过memoryId 隔离 store 实现ChatMemoryStore 重写方法进行存储
        streamingChatModel = "openAiStreamingChatModel", // 流式调用
//        contentRetriever =  "向量存储",// 配置EmbeddingStore 通过ClassPathDocumentLoader 导入文本引入box文档解析依赖
//                                      //通过documentSplitters.recursive(,)文档切割
                                        // 在通过配置EmbeddingStoreIngestor.builder() 配置存储对象，向量分割模型，文本切割器
                                        //
        tools = "calculatorTool"

)
public interface ToolService {
    String chat(@MemoryId int userid,@UserMessage String message);
}
