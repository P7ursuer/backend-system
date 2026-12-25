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

    @Insert("INSERT INTO refund_record (order_no, refund_no, amount, reason, status, apply_by) " +
            "VALUES (#{orderNo}, #{refundNo}, #{amount}, #{reason}, #{status}, #{applyBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RefundRecord record);

    @Update("UPDATE refund_record SET status = #{status}, approve_by = #{approveBy}, approve_time = NOW(), " +
            "remark = #{remark} WHERE id = #{id}")
    int approve(@Param("id") Long id, @Param("status") String status,
                @Param("approveBy") String approveBy, @Param("remark") String remark);
}
