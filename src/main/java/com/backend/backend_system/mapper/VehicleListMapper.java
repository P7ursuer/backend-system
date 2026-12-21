package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.VehicleList;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface VehicleListMapper {

    @Select("<script>" +
            "SELECT * FROM vehicle_list WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='listType != null and listType != \"\"'> AND list_type = #{listType}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<VehicleList> selectPage(@Param("plateNo") String plateNo, @Param("listType") String listType,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM vehicle_list WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='listType != null and listType != \"\"'> AND list_type = #{listType}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("listType") String listType);

    @Select("SELECT * FROM vehicle_list WHERE id = #{id}")
    VehicleList findById(Long id);

    @Select("SELECT * FROM vehicle_list WHERE plate_no = #{plateNo} AND list_type = #{listType} AND status = 0 " +
            "AND (end_time IS NULL OR end_time > NOW()) ORDER BY id DESC LIMIT 1")
    VehicleList findActive(@Param("plateNo") String plateNo, @Param("listType") String listType);

    @Insert("INSERT INTO vehicle_list (plate_no, list_type, reason, status, start_time, end_time) " +
            "VALUES (#{plateNo}, #{listType}, #{reason}, #{status}, #{startTime}, #{endTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(VehicleList list);

    @Update("UPDATE vehicle_list SET plate_no = #{plateNo}, list_type = #{listType}, reason = #{reason}, " +
            "status = #{status}, start_time = #{startTime}, end_time = #{endTime} WHERE id = #{id}")
    int update(VehicleList list);

    @Delete("DELETE FROM vehicle_list WHERE id = #{id}")
    int deleteById(Long id);
}
