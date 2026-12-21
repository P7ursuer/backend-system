package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ParkingArea;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ParkingAreaMapper {

    @Select("<script>" +
            "SELECT * FROM parking_area WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='areaName != null and areaName != \"\"'> AND area_name LIKE CONCAT('%', #{areaName}, '%')</if>" +
            " ORDER BY sort ASC, id ASC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingArea> selectPage(@Param("lotId") Long lotId, @Param("areaName") String areaName,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_area WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='areaName != null and areaName != \"\"'> AND area_name LIKE CONCAT('%', #{areaName}, '%')</if>" +
            "</script>")
    long count(@Param("lotId") Long lotId, @Param("areaName") String areaName);

    @Select("SELECT * FROM parking_area WHERE id = #{id}")
    ParkingArea findById(Long id);

    @Select("SELECT * FROM parking_area WHERE lot_id = #{lotId} ORDER BY sort ASC")
    List<ParkingArea> selectByLotId(Long lotId);

    @Insert("INSERT INTO parking_area (lot_id, area_name, area_code, floor_no, image_url, map_url, sort, remark) " +
            "VALUES (#{lotId}, #{areaName}, #{areaCode}, #{floorNo}, #{imageUrl}, #{mapUrl}, #{sort}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParkingArea area);

    @Update("UPDATE parking_area SET lot_id = #{lotId}, area_name = #{areaName}, area_code = #{areaCode}, " +
            "floor_no = #{floorNo}, image_url = #{imageUrl}, map_url = #{mapUrl}, sort = #{sort}, remark = #{remark} WHERE id = #{id}")
    int update(ParkingArea area);

    @Delete("DELETE FROM parking_area WHERE id = #{id}")
    int deleteById(Long id);
}
