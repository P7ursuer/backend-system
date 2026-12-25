package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.VehicleAccessRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface VehicleAccessRecordMapper {

    @Select("<script>" +
            "SELECT * FROM vehicle_access_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='entranceExit != null and entranceExit != \"\"'> AND entrance_exit = #{entranceExit}</if>" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            " ORDER BY pass_time DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<VehicleAccessRecord> selectPage(@Param("plateNo") String plateNo, @Param("entranceExit") String entranceExit,
                                         @Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
                                         @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM vehicle_access_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='entranceExit != null and entranceExit != \"\"'> AND entrance_exit = #{entranceExit}</if>" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("entranceExit") String entranceExit,
               @Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds);

    @Select("SELECT * FROM vehicle_access_record WHERE id = #{id}")
    VehicleAccessRecord findById(Long id);

    @Select("SELECT * FROM vehicle_access_record WHERE plate_no = #{plateNo} AND entrance_exit = 'IN' " +
            "ORDER BY pass_time DESC LIMIT 1")
    VehicleAccessRecord findLatestIn(String plateNo);

    @Insert("INSERT INTO vehicle_access_record (lot_id, plate_no, recognize_plate, entrance_exit, device_id, " +
            "pass_time, image_url, is_manual) VALUES (#{lotId}, #{plateNo}, #{recognizePlate}, #{entranceExit}, " +
            "#{deviceId}, #{passTime}, #{imageUrl}, #{isManual})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(VehicleAccessRecord record);

    @Update("UPDATE vehicle_access_record SET recognize_plate = #{recognizePlate}, plate_no = #{plateNo} WHERE id = #{id}")
    int correct(@Param("id") Long id, @Param("plateNo") String plateNo, @Param("recognizePlate") String recognizePlate);
}
