package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.OpenGateRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OpenGateRecordMapper {

    @Select("<script>" +
            "SELECT * FROM open_gate_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<OpenGateRecord> selectPage(@Param("plateNo") String plateNo, @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM open_gate_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo);

    @Insert("INSERT INTO open_gate_record (device_id, lot_id, plate_no, reason, operator_id, operator_name, image_url) " +
            "VALUES (#{deviceId}, #{lotId}, #{plateNo}, #{reason}, #{operatorId}, #{operatorName}, #{imageUrl})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OpenGateRecord record);
}
