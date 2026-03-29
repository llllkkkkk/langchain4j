package com.example.langchain4j_springboot;

import com.example.langchain4j_springboot.pojo.Reservation;
import com.example.langchain4j_springboot.service.ReservationService;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

/**
 * ReaservationServiceText 类的描述信息
 *
 * @author 12427
 * @since 2025/9/15 19:50
 */
@SpringBootTest
public class ReaservationServiceText {
    @Autowired
            private ReservationService reservationService;
//    测试添加
    @Test
    void insert() {
        Reservation reservation = new Reservation(null, "张三", "男", "12345678901", LocalDateTime.now(), "北京", 5);
        reservationService.insert(reservation);
    }
//      ces 查询
    @Test
    void findByPhone() {
        Reservation reservation = reservationService.findByPhone("12345678901");
        System.out.println(reservation);
    }
    @Autowired
    private OpenAiChatModel openAiChatModel;
    @Test
    public  void chats(){
        String result = openAiChatModel.chat("你是谁");
        System.out.println(result);
    }
}
