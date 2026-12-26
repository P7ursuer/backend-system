package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.InvoiceRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface InvoiceRequestMapper {

    @Insert("INSERT INTO invoice_request (user_id, order_no, plate_no, amount, title_type, title_name, " +
            "tax_no, email, status) VALUES (#{userId}, #{orderNo}, #{plateNo}, #{amount}, #{titleType}, " +
            "#{titleName}, #{taxNo}, #{email}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(InvoiceRequest request);

    @Select("SELECT * FROM invoice_request WHERE order_no = #{orderNo}")
    InvoiceRequest findByOrderNo(String orderNo);

    @Select("SELECT * FROM invoice_request WHERE user_id = #{userId} ORDER BY id DESC LIMIT #{limit}")
    List<InvoiceRequest> selectByUser(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT * FROM invoice_request WHERE id = #{id}")
    InvoiceRequest findById(Long id);

    @Select("<script>" +
            "SELECT * FROM invoice_request WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<InvoiceRequest> selectPage(@Param("plateNo") String plateNo, @Param("status") String status,
                                    @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM invoice_request WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("status") String status);

    /** 仅待开票的申请可变更状态，避免并发下重复开票/驳回 */
    @Update("UPDATE invoice_request SET status = #{status}, remark = #{remark} " +
            "WHERE id = #{id} AND status = 'PENDING'")
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("remark") String remark);
}
