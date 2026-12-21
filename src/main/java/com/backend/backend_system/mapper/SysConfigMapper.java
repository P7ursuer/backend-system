package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SysConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysConfigMapper {

    @Select("<script>" +
            "SELECT * FROM sys_config WHERE 1 = 1" +
            "<if test='configName != null and configName != \"\"'> AND config_name LIKE CONCAT('%', #{configName}, '%')</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<SysConfig> selectPage(@Param("configName") String configName, @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_config WHERE 1 = 1" +
            "<if test='configName != null and configName != \"\"'> AND config_name LIKE CONCAT('%', #{configName}, '%')</if>" +
            "</script>")
    long count(@Param("configName") String configName);

    @Select("SELECT * FROM sys_config WHERE config_key = #{configKey}")
    SysConfig findByKey(String configKey);

    @Select("SELECT * FROM sys_config WHERE id = #{id}")
    SysConfig findById(Long id);

    @Insert("INSERT INTO sys_config (config_name, config_key, config_value, remark) " +
            "VALUES (#{configName}, #{configKey}, #{configValue}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysConfig config);

    @Update("UPDATE sys_config SET config_name = #{configName}, config_value = #{configValue}, remark = #{remark} WHERE id = #{id}")
    int update(SysConfig config);

    @Delete("DELETE FROM sys_config WHERE id = #{id}")
    int deleteById(Long id);
}
