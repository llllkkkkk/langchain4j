package com.example.langchain4j_springboot.service;

import com.example.langchain4j_springboot.mapper.ReservationMapper;
import com.example.langchain4j_springboot.pojo.Reservation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * ReservationService 类的描述信息
 *
 * @author 12427
 * @since 2025/9/15 19:46
 */
@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationMapper reservationMapper;

    public Reservation insert(Reservation reservation) {
        return reservationMapper.insert(reservation);
    }

    public Reservation findByPhone(String phone) {
        return reservationMapper.findByPhone(phone);
    }
}
