package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.FeeRuleTemplate;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FeeRuleTemplateMapper {

    @Select("<script>" +
            "SELECT * FROM fee_rule_template WHERE 1 = 1" +
            "<if test='templateName != null and templateName != \"\"'> AND template_name LIKE CONCAT('%', #{templateName}, '%')</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<FeeRuleTemplate> selectPage(@Param("templateName") String templateName, @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM fee_rule_template WHERE 1 = 1" +
            "<if test='templateName != null and templateName != \"\"'> AND template_name LIKE CONCAT('%', #{templateName}, '%')</if>" +
            "</script>")
    long count(@Param("templateName") String templateName);

    @Select("SELECT * FROM fee_rule_template WHERE id = #{id}")
    FeeRuleTemplate findById(Long id);

    @Insert("INSERT INTO fee_rule_template (template_name, template_content, remark) " +
            "VALUES (#{templateName}, #{templateContent}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FeeRuleTemplate template);

    @Update("UPDATE fee_rule_template SET template_name = #{templateName}, template_content = #{templateContent}, " +
            "remark = #{remark} WHERE id = #{id}")
    int update(FeeRuleTemplate template);

    @Delete("DELETE FROM fee_rule_template WHERE id = #{id}")
    int deleteById(Long id);
}
