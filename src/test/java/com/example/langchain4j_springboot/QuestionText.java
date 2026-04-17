package com.example.langchain4j_springboot;

import com.example.langchain4j_springboot.aiservice.LegelAdvisor;
import com.example.langchain4j_springboot.prompt.Question;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * QuestionText 类的描述信息
 *
 * @author 12427
 * @since 2026/4/17 19:08
 */
@SpringBootTest
public class QuestionText {
    @Autowired
    private LegelAdvisor legelAdvisor;

    @Test
    void Question01() {
        Question question = new Question();
        question.setName("中国民法典");
        question.setQues("打架");
        String question1 = legelAdvisor.question(question);
        System.out.println(question1);
    }
}
