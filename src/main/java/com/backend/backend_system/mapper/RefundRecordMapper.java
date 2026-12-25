package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.RefundRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RefundRecordMapper {

    @Select("<script>" +
            "SELECT * FROM refund_record WHERE 1 = 1" +
            "<if test='orderNo != null and orderNo != \"\"'> AND order_no = #{orderNo}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND order_no IN (SELECT order_no FROM parking_order WHERE lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach>)</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<RefundRecord> selectPage(@Param("orderNo") String orderNo, @Param("status") String status,
                                  @Param("lotIds") List<Long> lotIds,
                                  @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM refund_record WHERE 1 = 1" +
            "<if test='orderNo != null and orderNo != \"\"'> AND order_no = #{orderNo}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND order_no IN (SELECT order_no FROM parking_order WHERE lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach>)</if>" +
            "</script>")
    long count(@Param("orderNo") String orderNo, @Param("status") String status,
               @Param("lotIds") List<Long> lotIds);

    @Select("SELECT * FROM refund_record WHERE id = #{id}")
    RefundRecord findById(Long id);

    /** 同一订单最近一条退款申请，用于 App 重复提交校验 */
    @Select("SELECT * FROM refund_record WHERE order_no = #{orderNo} ORDER BY id DESC LIMIT 1")
    RefundRecord findLatestByOrderNo(String orderNo);

    /** App「我的退款」：按车主绑定车牌反查订单对应的退款单 */
    @Select("<script>" +
            "SELECT r.* FROM refund_record r JOIN parking_order o ON r.order_no = o.order_no " +
            "WHERE o.plate_no IN " +
            "<foreach collection='plates' item='plate' open='(' separator=',' close=')'>#{plate}</foreach>" +
            " ORDER BY r.id DESC LIMIT #{limit}" +
            "</script>")
    List<RefundRecord> selectByPlates(@Param("plates") List<String> plates, @Param("limit") int limit);

    @Insert("INSERT INTO refund_record (order_no, refund_no, amount, reason, status, apply_by) " +
            "VALUES (#{orderNo}, #{refundNo}, #{amount}, #{reason}, #{status}, #{applyBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RefundRecord record);

    @Update("UPDATE refund_record SET status = #{status}, approve_by = #{approveBy}, approve_time = NOW(), " +
            "remark = #{remark} WHERE id = #{id}")
    int approve(@Param("id") Long id, @Param("status") String status,
                @Param("approveBy") String approveBy, @Param("remark") String remark);
}
