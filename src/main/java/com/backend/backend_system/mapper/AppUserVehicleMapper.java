package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.AppUserVehicle;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AppUserVehicleMapper {

    @Select("SELECT * FROM app_user_vehicle WHERE plate_no = #{plateNo} LIMIT 1")
    AppUserVehicle findByPlate(String plateNo);

    @Select("SELECT * FROM app_user_vehicle WHERE user_id = #{userId} ORDER BY id")
    List<AppUserVehicle> selectByUser(Long userId);

    @Insert("INSERT INTO app_user_vehicle (user_id, plate_no, is_default) " +
            "VALUES (#{userId}, #{plateNo}, #{isDefault})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AppUserVehicle vehicle);

    @Update("UPDATE app_user_vehicle SET is_default = #{isDefault} WHERE id = #{id}")
    int updateDefault(@Param("id") Long id, @Param("isDefault") Integer isDefault);

    @Delete("DELETE FROM app_user_vehicle WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);
}
