package com.example.langchain4j_springboot.prompt;

import dev.langchain4j.model.input.structured.StructuredPrompt;
import lombok.Data;

/**
 * Question 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 19:05
 */
@Data
/**
 *  提示词的规定 范围
 * */
@StructuredPrompt("根据{{name}}法，解答{{ques}}问题" +
        "如果问题与法律无关，请回答：抱歉，只回答法律方面的内容")//提示词的 注解 约束
public class Question {
    private String name;
    private String ques;
}
