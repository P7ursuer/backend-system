package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.Vehicle;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface VehicleMapper {

    @Select("<script>" +
            "SELECT * FROM vehicle WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='vehicleCategory != null and vehicleCategory != \"\"'> AND vehicle_category = #{vehicleCategory}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<Vehicle> selectPage(@Param("plateNo") String plateNo, @Param("vehicleCategory") String vehicleCategory,
                             @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM vehicle WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='vehicleCategory != null and vehicleCategory != \"\"'> AND vehicle_category = #{vehicleCategory}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("vehicleCategory") String vehicleCategory);

    @Select("SELECT * FROM vehicle WHERE id = #{id}")
    Vehicle findById(Long id);

    @Select("SELECT * FROM vehicle WHERE plate_no = #{plateNo} LIMIT 1")
    Vehicle findByPlate(String plateNo);

    @Insert("INSERT INTO vehicle (plate_no, vehicle_category, vehicle_brand, vehicle_color, owner_name, " +
            "owner_phone, status, remark) VALUES (#{plateNo}, #{vehicleCategory}, #{vehicleBrand}, #{vehicleColor}, " +
            "#{ownerName}, #{ownerPhone}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Vehicle vehicle);

    @Update("UPDATE vehicle SET plate_no = #{plateNo}, vehicle_category = #{vehicleCategory}, " +
            "vehicle_brand = #{vehicleBrand}, vehicle_color = #{vehicleColor}, owner_name = #{ownerName}, " +
            "owner_phone = #{ownerPhone}, status = #{status}, remark = #{remark} WHERE id = #{id}")
    int update(Vehicle vehicle);

    @Delete("DELETE FROM vehicle WHERE id = #{id}")
    int deleteById(Long id);
}
