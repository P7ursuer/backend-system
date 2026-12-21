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
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<RefundRecord> selectPage(@Param("orderNo") String orderNo, @Param("status") String status,
                                  @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM refund_record WHERE 1 = 1" +
            "<if test='orderNo != null and orderNo != \"\"'> AND order_no = #{orderNo}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("orderNo") String orderNo, @Param("status") String status);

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
