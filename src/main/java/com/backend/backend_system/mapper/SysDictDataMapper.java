package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SysDictData;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysDictDataMapper {

    @Select("<script>" +
            "SELECT * FROM sys_dict_data WHERE 1 = 1" +
            "<if test='dictType != null and dictType != \"\"'> AND dict_type = #{dictType}</if>" +
            "<if test='dictLabel != null and dictLabel != \"\"'> AND dict_label LIKE CONCAT('%', #{dictLabel}, '%')</if>" +
            " ORDER BY sort ASC, id ASC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<SysDictData> selectPage(@Param("dictType") String dictType, @Param("dictLabel") String dictLabel,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_dict_data WHERE 1 = 1" +
            "<if test='dictType != null and dictType != \"\"'> AND dict_type = #{dictType}</if>" +
            "<if test='dictLabel != null and dictLabel != \"\"'> AND dict_label LIKE CONCAT('%', #{dictLabel}, '%')</if>" +
            "</script>")
    long count(@Param("dictType") String dictType, @Param("dictLabel") String dictLabel);

    @Select("SELECT * FROM sys_dict_data WHERE dict_type = #{dictType} AND status = 0 ORDER BY sort ASC")
    List<SysDictData> selectByType(String dictType);

    @Select("SELECT * FROM sys_dict_data WHERE id = #{id}")
    SysDictData findById(Long id);

    @Insert("INSERT INTO sys_dict_data (dict_type, dict_label, dict_value, sort, status, remark) " +
            "VALUES (#{dictType}, #{dictLabel}, #{dictValue}, #{sort}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysDictData data);

    @Update("UPDATE sys_dict_data SET dict_type = #{dictType}, dict_label = #{dictLabel}, " +
            "dict_value = #{dictValue}, sort = #{sort}, status = #{status}, remark = #{remark} WHERE id = #{id}")
    int update(SysDictData data);

    @Delete("DELETE FROM sys_dict_data WHERE id = #{id}")
    int deleteById(Long id);
}
