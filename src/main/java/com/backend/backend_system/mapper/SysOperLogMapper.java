package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SysOperLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysOperLogMapper {

    @Select("<script>" +
            "SELECT * FROM sys_oper_log WHERE 1 = 1" +
            "<if test='operName != null and operName != \"\"'> AND oper_name LIKE CONCAT('%', #{operName}, '%')</if>" +
            "<if test='title != null and title != \"\"'> AND title LIKE CONCAT('%', #{title}, '%')</if>" +
            " ORDER BY oper_time DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<SysOperLog> selectPage(@Param("operName") String operName, @Param("title") String title,
                                @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_oper_log WHERE 1 = 1" +
            "<if test='operName != null and operName != \"\"'> AND oper_name LIKE CONCAT('%', #{operName}, '%')</if>" +
            "<if test='title != null and title != \"\"'> AND title LIKE CONCAT('%', #{title}, '%')</if>" +
            "</script>")
    long count(@Param("operName") String operName, @Param("title") String title);

    @Insert("INSERT INTO sys_oper_log (title, business_type, method, request_method, oper_name, oper_url, " +
            "oper_ip, oper_param, status, error_msg) VALUES (#{title}, #{businessType}, #{method}, #{requestMethod}, " +
            "#{operName}, #{operUrl}, #{operIp}, #{operParam}, #{status}, #{errorMsg})")
    int insert(SysOperLog log);

    @Delete("DELETE FROM sys_oper_log WHERE id = #{id}")
    int deleteById(Long id);
}
