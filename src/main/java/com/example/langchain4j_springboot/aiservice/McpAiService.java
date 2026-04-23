package com.example.langchain4j_springboot.aiservice;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

/**
 * McpAiService 类的描述信息
 *
 * @author 12427
 * @since 2026/4/23 11:25
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT)
public interface McpAiService {

    Flux<String> chat(String message);
}
