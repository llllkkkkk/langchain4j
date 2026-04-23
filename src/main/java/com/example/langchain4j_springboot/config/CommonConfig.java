package com.example.langchain4j_springboot.config;

import com.drew.tools.FileUtil;
import com.example.langchain4j_springboot.aiservice.ConsultantService;
import com.example.langchain4j_springboot.repository.RedisChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.*;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
//import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
//import io.pinecone.PineconeClient;
import org.apache.poi.hslf.util.SystemTimeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.xml.crypto.Data;
import java.io.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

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

//    @Autowired
//    private PineconeClient pineconeClient;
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
    public EmbeddingStore store() { //EmbeddingStore 对象，这个对象名称不能复用，所以用的store
//        1.加载 文档  内存
//        List<Document> documents = ClassPathDocumentLoader.loadDocuments("content",new ApachePdfBoxDocumentParser());
        /**
         *     加个文档解析器  pdf 需要引入依赖
         */
//        FileSystemDocumentLoader.loadDocument(,) 加载文档 并且使用 apachebox 文档解析器
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("content",
                new ApachePdfBoxDocumentParser());

//      通过绝对路经
//      List<Document> content = FileSystemDocumentLoader.loadDocuments("E:\\kuanjia\\langchain4j_springboot\\src\\main\\resources\\content\\西北大学.md");
//        2.构建 向量 数据库操作对象 这只是内存的
        InMemoryEmbeddingStore store = new InMemoryEmbeddingStore();
//        redis 存储向量 向量数据库  redisEmbeddingStore 需要导入依赖 并且安装数据库

//        文档解析器
//        TextDocumentParser documentParser = new TextDocumentParser();
        /**
         *             分割器
         *  自定义文档    EmbeddingStoreIngestor 属性赋值
         *
         *  每个片段内容  下个片段重合内容
         */
//        DocumentByParagraphSplitter 按段络分割
//        DocumentByLineSplitter 按行分割
//        DocumentByCharacterSplitter 按字符分割
//        DocumentBySentenceSplitter  按句子文档分割
//        DocumentByWordSplitter   按单词分割
//        DocumentSplitters.recursive()  递归分割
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

    /**
     * 通过 查询数据库 将内容写入 文件 在加载文件 在分割 在使用向量模型向量化 最后存储到对应的 向量数据库
     * FileSystemDocumentLoader
     * DocumentSplitters
     * EmbeddingStoreIngestor
     */
    public String embeddingIndex() {
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("a.txt");
        DocumentSplitter recursive = DocumentSplitters.recursive(300, 100);//分割
        EmbeddingStoreIngestor.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(new InMemoryEmbeddingStore<>())
                .documentSplitter(recursive)
                .build().ingest(documents);// 加载文档
        return "success";
    }

    /**
     * 查询  EmbeddingSearchResult
     */
    public  List<String> GetEmbeddingSearch(String message) {
//        1. 将用户消息向量化
        EmbeddingSearchRequest.EmbeddingSearchRequestBuilder requestBuilder = EmbeddingSearchRequest.builder()
                .maxResults(2)
                .minScore(0.7)
                .queryEmbedding(embeddingModel.embed(message).content());
        InMemoryEmbeddingStore<String> inMemoryEmbeddingStore = new InMemoryEmbeddingStore<>();
        EmbeddingSearchResult<String> search = inMemoryEmbeddingStore.search(requestBuilder.build());
        return search.matches().stream().map(x->x.embedding().toString()).collect(Collectors.toList());
    }

    /**  MCP 协议 本地通过stdio 的pinon线程之间的通信   和streamable HTTP 传输
     *   JSON 格式的数据
     *
     *客户端服务架构  mcp host, mcp client ,mcp server
     * AI 应用和服务工具 定义的接口统一
     *
     * 工具服务需要调用接口: 1.Tools/list (用来返回方法列表)
     *                   2. Tools/call (用于执行方法并且放回结果)。
     *                   3. notifications/tools/list_changed (服务端主动推送，告知客户端方法更新)
     *
     * MCP(协议) 和 function Calling(工具调用) 不是一样的，
     */
    /**
     * pinecion 向量存储数据库
     */
/* @Bean
 public EmbeddingStore<TextSegment> embeddingStore1(){
     PineconeEmbeddingStore.builder()
             .apiKey("")// api key
             .index("")// 指定所有
             .nameSpace("指定名称空间不存在 就会创建")
             .createIndex(PineconserverIndexConfig.build()
             .cloud("AWS 索引部署在AWS服务器上")
             .regin("索引在Aws分区位置)
             .dimension(embeddingModel.dimension())// 指点索引向量维度 和embeddedModel
             .buile())
             .build;
        return  这个结果

 }*/
    //    TODO 构建向量数据库 检索对象

//       用户请求 首先向量化 在向量数据库搜索 然后 在一起请求 到llm 大模型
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
