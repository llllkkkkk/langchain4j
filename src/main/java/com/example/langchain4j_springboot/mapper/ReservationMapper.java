package com.example.langchain4j_springboot.mapper;

import com.example.langchain4j_springboot.pojo.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * ReservationMapper 类的描述信息
 *
 * @author 12427
 * @since 2025/9/15 19:44
 */
@Mapper
public interface ReservationMapper {
//    1. 存取用户消息
    @Select("insert into reservation (id,name,gender,phone,communication_time,province,estimated_score) values (#{id},#{name},#{gender},#{phone},#{communicationTime},#{province},#{estimatedScore})")
    public Reservation insert(Reservation reservation);
//    根据手机号查询
    @Select("select * from reservation where phone = #{phone}")
    public Reservation findByPhone(String phone);
}
