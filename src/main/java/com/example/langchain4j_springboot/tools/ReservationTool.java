package com.example.langchain4j_springboot.tools;

import com.example.langchain4j_springboot.pojo.Reservation;
import com.example.langchain4j_springboot.service.ReservationService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * ReservationTool 类的描述信息
 *
 * @author 12427
 * @since 2025/9/16 1:35
 */
@Component
public class ReservationTool {

    @Autowired
    private com.example.langchain4j_springboot.service.ReservationService ReservationService;

    @Tool("志愿填报服务")
    public void addReservation(
            @P("考生姓名") String name,
            @P("考生性别") String gender,
            @P("考生手机号") String phone,
            @P("预约时间，格式yyyy-MM-dd 'T HH:mm") String communicationTime,
            @P("省") String province,
            @P("预计分数") Integer estimatedScore
    ){
        Reservation reservation = new Reservation(null, name, gender, phone, LocalDateTime.parse(communicationTime), province, estimatedScore);
        ReservationService.insert(reservation);
    }
    public Reservation findByPhone(@P("考生手机号") String phone) {
        return ReservationService.findByPhone(phone);
    }
}
