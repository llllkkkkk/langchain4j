package com.example.langchain4j_springboot.repository;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import javax.xml.crypto.Data;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * RedisChatMemoryStore 类的描述信息
 * <p>
 * 会话记录 持久化
 */
@Repository
public class RedisChatMemoryStore implements ChatMemoryStore {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
//        获取会话记录
        String json = redisTemplate.opsForValue().get(memoryId);

        redisTemplate.opsForValue().setBit("user:1112", 1, true);
        List<ChatMessage> list = ChatMessageDeserializer.messagesFromJson(json);
        return list;
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        //更新会话消息
        // 把list 转成 json 数据
        String json = ChatMessageSerializer.messagesToJson(list);
        // 把json数据存入 redis 中
        redisTemplate.opsForValue().set(memoryId.toString(), json, Duration.ofDays(1)); // 过期时间
    }

    @Override
    public void deleteMessages(Object memoryId) {
        redisTemplate.delete(memoryId.toString());
    }
}
