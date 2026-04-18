package com.example.langchain4j_springboot;

import com.example.langchain4j_springboot.aiservice.ToolService;
import dev.langchain4j.service.spring.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * ToolText 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 23:05
 * <p>
 * tool 的测试类
 */
@SpringBootTest
public class ToolText {
    @Autowired
    private ToolService toolService;
    @Test
    void ToolText01() {
        String chat = toolService.chat(1, "22+3等于多少");
        System.out.println(chat);
    }
}
