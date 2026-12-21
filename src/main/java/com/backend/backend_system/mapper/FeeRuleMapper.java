package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.FeeRule;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FeeRuleMapper {

    @Select("<script>" +
            "SELECT * FROM fee_rule WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='vehicleCategory != null and vehicleCategory != \"\"'> AND vehicle_category = #{vehicleCategory}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<FeeRule> selectPage(@Param("lotId") Long lotId, @Param("vehicleCategory") String vehicleCategory,
                             @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM fee_rule WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='vehicleCategory != null and vehicleCategory != \"\"'> AND vehicle_category = #{vehicleCategory}</if>" +
            "</script>")
    long count(@Param("lotId") Long lotId, @Param("vehicleCategory") String vehicleCategory);

    @Select("SELECT * FROM fee_rule WHERE id = #{id}")
    FeeRule findById(Long id);

    @Select("SELECT * FROM fee_rule WHERE lot_id = #{lotId} AND vehicle_category = #{vehicleCategory} " +
            "AND status = 0 ORDER BY id DESC LIMIT 1")
    FeeRule findByLotAndCategory(@Param("lotId") Long lotId, @Param("vehicleCategory") String vehicleCategory);

    @Insert("INSERT INTO fee_rule (lot_id, vehicle_category, rule_name, free_minutes, first_period_minutes, " +
            "first_period_price, unit_period_minutes, unit_period_price, daily_cap, night_start, night_end, " +
            "night_unit_price, status, remark) VALUES (#{lotId}, #{vehicleCategory}, #{ruleName}, #{freeMinutes}, " +
            "#{firstPeriodMinutes}, #{firstPeriodPrice}, #{unitPeriodMinutes}, #{unitPeriodPrice}, #{dailyCap}, " +
            "#{nightStart}, #{nightEnd}, #{nightUnitPrice}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FeeRule rule);

    @Update("UPDATE fee_rule SET lot_id = #{lotId}, vehicle_category = #{vehicleCategory}, rule_name = #{ruleName}, " +
            "free_minutes = #{freeMinutes}, first_period_minutes = #{firstPeriodMinutes}, " +
            "first_period_price = #{firstPeriodPrice}, unit_period_minutes = #{unitPeriodMinutes}, " +
            "unit_period_price = #{unitPeriodPrice}, daily_cap = #{dailyCap}, night_start = #{nightStart}, " +
            "night_end = #{nightEnd}, night_unit_price = #{nightUnitPrice}, status = #{status}, remark = #{remark} WHERE id = #{id}")
    int update(FeeRule rule);

    @Delete("DELETE FROM fee_rule WHERE id = #{id}")
    int deleteById(Long id);
}
