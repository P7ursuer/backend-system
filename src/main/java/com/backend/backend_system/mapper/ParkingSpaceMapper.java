package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ParkingSpace;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ParkingSpaceMapper {

    @Select("<script>" +
            "SELECT * FROM parking_space WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='areaId != null'> AND area_id = #{areaId}</if>" +
            "<if test='spaceNo != null and spaceNo != \"\"'> AND space_no LIKE CONCAT('%', #{spaceNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingSpace> selectPage(@Param("lotId") Long lotId, @Param("areaId") Long areaId,
                                  @Param("spaceNo") String spaceNo, @Param("status") String status,
                                  @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_space WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='areaId != null'> AND area_id = #{areaId}</if>" +
            "<if test='spaceNo != null and spaceNo != \"\"'> AND space_no LIKE CONCAT('%', #{spaceNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("lotId") Long lotId, @Param("areaId") Long areaId,
               @Param("spaceNo") String spaceNo, @Param("status") String status);

    @Select("SELECT * FROM parking_space WHERE id = #{id}")
    ParkingSpace findById(Long id);

    @Select("SELECT * FROM parking_space WHERE lot_id = #{lotId} ORDER BY id")
    List<ParkingSpace> selectByLotId(Long lotId);

    @Select("SELECT * FROM parking_space WHERE area_id = #{areaId} AND space_no = #{spaceNo}")
    ParkingSpace selectByAreaAndNo(@Param("areaId") Long areaId, @Param("spaceNo") String spaceNo);

    @Select("SELECT space_no FROM parking_space WHERE area_id = #{areaId}")
    List<String> selectNosByArea(Long areaId);

    @Insert("INSERT INTO parking_space (lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate, " +
            "sensor_id, camera_id, occupied_plate, remark) VALUES (#{lotId}, #{areaId}, #{spaceNo}, #{spaceType}, " +
            "#{status}, #{xCoordinate}, #{yCoordinate}, #{sensorId}, #{cameraId}, #{occupiedPlate}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParkingSpace space);

    @Update("UPDATE parking_space SET lot_id = #{lotId}, area_id = #{areaId}, space_no = #{spaceNo}, " +
            "space_type = #{spaceType}, x_coordinate = #{xCoordinate}, y_coordinate = #{yCoordinate}, " +
            "sensor_id = #{sensorId}, camera_id = #{cameraId}, remark = #{remark} WHERE id = #{id}")
    int update(ParkingSpace space);

    @Update("UPDATE parking_space SET status = #{status}, occupied_plate = #{occupiedPlate} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("occupiedPlate") String occupiedPlate);

    @Update("UPDATE parking_space SET occupied_plate = #{plate} WHERE id = #{id}")
    int bindVehicle(@Param("id") Long id, @Param("plate") String plate);

    @Delete("DELETE FROM parking_space WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(*) FROM parking_space WHERE lot_id = #{lotId}")
    long countByLot(Long lotId);

    @Select("SELECT COUNT(*) FROM parking_space WHERE area_id = #{areaId}")
    long countByArea(Long areaId);

    @Select("SELECT COUNT(*) FROM parking_space WHERE lot_id = #{lotId} AND status = 'FREE'")
    long countFreeByLot(Long lotId);

    @Select("SELECT status, COUNT(*) AS cnt FROM parking_space WHERE lot_id = #{lotId} GROUP BY status")
    List<Map<String, Object>> countGroupByStatus(Long lotId);

    @Select("SELECT a.area_name AS areaName, COUNT(s.id) AS total, " +
            "SUM(CASE WHEN s.status = 'FREE' THEN 1 ELSE 0 END) AS free " +
            "FROM parking_space s LEFT JOIN parking_area a ON s.area_id = a.id " +
            "WHERE s.lot_id = #{lotId} GROUP BY s.area_id, a.area_name")
    List<Map<String, Object>> statByArea(Long lotId);

    @Select("SELECT * FROM parking_space WHERE lot_id = #{lotId} AND status = 'FREE' ORDER BY id LIMIT #{limit}")
    List<ParkingSpace> selectFreeSpaces(@Param("lotId") Long lotId, @Param("limit") int limit);

    @Select("SELECT * FROM parking_space WHERE occupied_plate = #{plate} AND status = 'OCCUPIED' ORDER BY id DESC LIMIT 1")
    ParkingSpace selectByOccupiedPlate(String plate);

    @Select("SELECT COUNT(*) FROM parking_space")
    long countAll();

    @Select("SELECT COUNT(*) FROM parking_space WHERE status = 'FREE'")
    long countAllFree();

    @Select("SELECT COUNT(*) FROM parking_space WHERE status = 'OCCUPIED'")
    long countAllOccupied();
}
