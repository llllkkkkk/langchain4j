package com.example.langchain4j_springboot;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.stream.Collectors;

/**
 * EmbeddingStoreText 类的描述信息
 *
 * @author 12427
 * @since 2026/4/22 16:35
 */
@SpringBootTest
public class EmbeddingStoreText {
    @Autowired
    private EmbeddingModel embeddingModel;

    @Test
    public List<String> EmbeddingSearch() {
        List<String> rawTexts = List.of(
                "你好，我是AI助手",
                "谢谢，很高兴为你服务",
                "请问有什么可以帮助你的？",
                "今天天气很好"
        );
        InMemoryEmbeddingStore<Object> store = new InMemoryEmbeddingStore<>();
        // 批量转向量并存储
        for (String text : rawTexts) {
            Embedding embedding = embeddingModel.embed(text).content();
            store.add(embedding, TextSegment.from(text));
        }
//        1. 将用户消息向量化
        String message = " 撒撒啊谢谢";
//        2.// 构建检索条件（企业常用：相似度阈值0.6，最多返回3条）
        EmbeddingSearchRequest.EmbeddingSearchRequestBuilder requestBuilder = EmbeddingSearchRequest.builder()
                .maxResults(2)
                .minScore(0.7)
                .queryEmbedding(embeddingModel.embed(message).content());
//        在向量数据库中寻找
        EmbeddingSearchResult<Object> search = store.search(requestBuilder.build());
        return search.matches().stream().map(x -> x.embedding().toString()).collect(Collectors.toList());
    }
}
