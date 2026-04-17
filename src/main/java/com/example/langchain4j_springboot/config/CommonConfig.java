package com.example.langchain4j_springboot.config;

import com.example.langchain4j_springboot.aiservice.ConsultantService;
import com.example.langchain4j_springboot.repository.RedisChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * commonconfig 类的描述信息
 *
 * @author 12427
 * @since 2025/9/14 17:58
 */
@Configuration

public class CommonConfig {
    @Autowired
    private OpenAiChatModel model;
    //    注入向量模型
    @Autowired
    private EmbeddingModel embeddingModel; // 阿里百炼 向量模型
    /**
     * 注入 redischatmesmoryStore  记录存储
     */
    @Autowired
    private RedisChatMemoryStore redisChatMemoryStore;
//    @Bean
//    public ConsultantService consultantService() {
//        ConsultantService consultantService = AiServices.builder(ConsultantService.class)
//                .chatModel(model)
//                .build();
//        return consultantService;
//    }

    //   设置会话记录  存储20条
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();
    }

    /**
     * 构建chatMemoryProvider 对象 会话隔离 根据id
     */
    @Bean
    public ChatMemoryProvider chatMemoryProvider() {

        ChatMemoryProvider chatMemoryProvider = new ChatMemoryProvider() {
            @Override
            public ChatMemory get(Object memoryId) {
                return MessageWindowChatMemory.builder() // 这里面 通过 ChatMemoryStore store; 实现会话持久化 默认储存在内存
                        .maxMessages(20)
//                        .chatMemoryStore(redisChatMemoryStore)// 会话记录 持久化
                        .chatMemoryStore(new InMemoryChatMemoryStore())
                        .id(memoryId)
                        .build();
            }
        };
        return chatMemoryProvider;
    }

    //  TODO 构建 向量数据库操作对象  RAG 知识库
//    @Bean
    public EmbeddingStore store() { //EmbeddingStore 对象，这个对象 名称不能复用，所以用的store
//        1.加载 文档  内存
//        List<Document> documents = ClassPathDocumentLoader.loadDocuments("content");
        /**
         *     加个文档解析器  pdf 需要引入依赖
         */
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("content",
                new ApachePdfBoxDocumentParser());
//      通过绝对路经
//      List<Document> content = FileSystemDocumentLoader.loadDocuments("E:\\kuanjia\\langchain4j_springboot\\src\\main\\resources\\content\\西北大学.md");
//        2.构建 向量 数据库操作对象 这只是内存的
        InMemoryEmbeddingStore store = new InMemoryEmbeddingStore();

//        redis 存储向量 向量数据库  redisEmbeddingStore 需要导入依赖 并且安装数据库
        /**
         *  自定义文档 分割器 给  EmbeddingStoreIngestor 属性赋值
         *
         *  每个片段内容  下个片段重合内容
         */
        DocumentSplitter recursive = DocumentSplitters.recursive(300, 100);
//        3.构建一个 EmbaddingStoreIngestor对象，完成文本数据  切割，向量化 ，存储
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(store) // 存储对象  向量 //  或者使用 RedisEmbeddingStore
                .embeddingModel(embeddingModel) // 指定向量模型
                .documentSplitter(recursive)  // 自定义 文本 分割器
                .build();
        ingestor.ingest(documents); // 数据加载到数据库中 存储数据  会分割
        return store;
    }

    //    TODO 构建向量数据库 检索对象
//    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore store) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store) //  检索
                .embeddingModel(embeddingModel) //向量模型
                .minScore(0.5) // 度数
                .maxResults(3) // 数据3
                .build();
    }
}
