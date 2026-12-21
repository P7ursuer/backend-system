package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SysDictType;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysDictTypeMapper {

    @Select("<script>" +
            "SELECT * FROM sys_dict_type WHERE 1 = 1" +
            "<if test='dictName != null and dictName != \"\"'> AND dict_name LIKE CONCAT('%', #{dictName}, '%')</if>" +
            "<if test='dictType != null and dictType != \"\"'> AND dict_type LIKE CONCAT('%', #{dictType}, '%')</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<SysDictType> selectPage(@Param("dictName") String dictName, @Param("dictType") String dictType,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_dict_type WHERE 1 = 1" +
            "<if test='dictName != null and dictName != \"\"'> AND dict_name LIKE CONCAT('%', #{dictName}, '%')</if>" +
            "<if test='dictType != null and dictType != \"\"'> AND dict_type LIKE CONCAT('%', #{dictType}, '%')</if>" +
            "</script>")
    long count(@Param("dictName") String dictName, @Param("dictType") String dictType);

    @Select("SELECT * FROM sys_dict_type WHERE id = #{id}")
    SysDictType findById(Long id);

    @Insert("INSERT INTO sys_dict_type (dict_name, dict_type, status, remark) " +
            "VALUES (#{dictName}, #{dictType}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysDictType type);

    @Update("UPDATE sys_dict_type SET dict_name = #{dictName}, dict_type = #{dictType}, " +
            "status = #{status}, remark = #{remark} WHERE id = #{id}")
    int update(SysDictType type);

    @Delete("DELETE FROM sys_dict_type WHERE id = #{id}")
    int deleteById(Long id);
}
