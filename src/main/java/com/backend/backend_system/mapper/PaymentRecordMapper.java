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
            "<if test='lotIds != null and lotIds.size() > 0'> AND order_no IN (SELECT order_no FROM parking_order WHERE lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach>)</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<PaymentRecord> selectPage(@Param("orderNo") String orderNo, @Param("channel") String channel,
                                   @Param("lotIds") List<Long> lotIds,
                                   @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM payment_record WHERE 1 = 1" +
            "<if test='orderNo != null and orderNo != \"\"'> AND order_no = #{orderNo}</if>" +
            "<if test='channel != null and channel != \"\"'> AND channel = #{channel}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND order_no IN (SELECT order_no FROM parking_order WHERE lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach>)</if>" +
            "</script>")
    long count(@Param("orderNo") String orderNo, @Param("channel") String channel,
               @Param("lotIds") List<Long> lotIds);

    @Select("SELECT * FROM payment_record WHERE order_no = #{orderNo} ORDER BY id DESC LIMIT 1")
    PaymentRecord findByOrderNo(String orderNo);

    @Select("SELECT COUNT(*) FROM payment_record WHERE transaction_no = #{transactionNo} AND status = 'SUCCESS'")
    long countSuccessByTransactionNo(String transactionNo);

    @Insert("INSERT INTO payment_record (order_no, transaction_no, channel, amount, status, notify_time, raw_data) " +
            "VALUES (#{orderNo}, #{transactionNo}, #{channel}, #{amount}, #{status}, #{notifyTime}, #{rawData})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PaymentRecord record);
}
