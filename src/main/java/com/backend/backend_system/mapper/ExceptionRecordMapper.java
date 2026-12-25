package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ExceptionRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ExceptionRecordMapper {

    @Select("<script>" +
            "SELECT * FROM exception_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='exceptionType != null and exceptionType != \"\"'> AND exception_type = #{exceptionType}</if>" +
            "<if test='handleStatus != null and handleStatus != \"\"'> AND handle_status = #{handleStatus}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ExceptionRecord> selectPage(@Param("plateNo") String plateNo, @Param("exceptionType") String exceptionType,
                                     @Param("handleStatus") String handleStatus,
                                     @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM exception_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='exceptionType != null and exceptionType != \"\"'> AND exception_type = #{exceptionType}</if>" +
            "<if test='handleStatus != null and handleStatus != \"\"'> AND handle_status = #{handleStatus}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("exceptionType") String exceptionType,
               @Param("handleStatus") String handleStatus);

    @Select("SELECT * FROM exception_record WHERE id = #{id}")
    ExceptionRecord findById(Long id);

    @Insert("INSERT INTO exception_record (lot_id, plate_no, exception_type, description, handle_type, handle_status, order_no) " +
            "VALUES (#{lotId}, #{plateNo}, #{exceptionType}, #{description}, #{handleType}, #{handleStatus}, #{orderNo})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExceptionRecord record);

    @Update("UPDATE exception_record SET handle_type = #{handleType}, handle_status = 'PROCESSED', " +
            "handle_by = #{handleBy}, handle_time = NOW(), order_no = #{orderNo} WHERE id = #{id}")
    int handle(@Param("id") Long id, @Param("handleType") String handleType,
               @Param("handleBy") String handleBy, @Param("orderNo") String orderNo);
}
