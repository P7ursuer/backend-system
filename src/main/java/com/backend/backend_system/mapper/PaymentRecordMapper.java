package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.PaymentRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PaymentRecordMapper {

    @Select("<script>" +
            "SELECT * FROM payment_record WHERE 1 = 1" +
            "<if test='orderNo != null and orderNo != \"\"'> AND order_no = #{orderNo}</if>" +
            "<if test='channel != null and channel != \"\"'> AND channel = #{channel}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<PaymentRecord> selectPage(@Param("orderNo") String orderNo, @Param("channel") String channel,
                                   @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM payment_record WHERE 1 = 1" +
            "<if test='orderNo != null and orderNo != \"\"'> AND order_no = #{orderNo}</if>" +
            "<if test='channel != null and channel != \"\"'> AND channel = #{channel}</if>" +
            "</script>")
    long count(@Param("orderNo") String orderNo, @Param("channel") String channel);

    @Select("SELECT * FROM payment_record WHERE order_no = #{orderNo} ORDER BY id DESC LIMIT 1")
    PaymentRecord findByOrderNo(String orderNo);

    @Insert("INSERT INTO payment_record (order_no, transaction_no, channel, amount, status, notify_time, raw_data) " +
            "VALUES (#{orderNo}, #{transactionNo}, #{channel}, #{amount}, #{status}, #{notifyTime}, #{rawData})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PaymentRecord record);
}
