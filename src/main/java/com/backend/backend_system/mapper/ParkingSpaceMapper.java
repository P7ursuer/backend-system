package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ParkingSpace;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ParkingSpaceMapper {

    @Select("<script>" +
            "SELECT * FROM parking_space WHERE deleted = 0" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='areaId != null'> AND area_id = #{areaId}</if>" +
            "<if test='spaceNo != null and spaceNo != \"\"'> AND space_no LIKE CONCAT('%', #{spaceNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingSpace> selectPage(@Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
                                  @Param("areaId") Long areaId,
                                  @Param("spaceNo") String spaceNo, @Param("status") String status,
                                  @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_space WHERE deleted = 0" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='areaId != null'> AND area_id = #{areaId}</if>" +
            "<if test='spaceNo != null and spaceNo != \"\"'> AND space_no LIKE CONCAT('%', #{spaceNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
               @Param("areaId") Long areaId,
               @Param("spaceNo") String spaceNo, @Param("status") String status);

    @Select("SELECT * FROM parking_space WHERE id = #{id} AND deleted = 0")
    ParkingSpace findById(Long id);

    @Select("SELECT * FROM parking_space WHERE lot_id = #{lotId} AND deleted = 0 ORDER BY id")
    List<ParkingSpace> selectByLotId(Long lotId);

    @Select("SELECT * FROM parking_space WHERE area_id = #{areaId} AND deleted = 0 ORDER BY space_no")
    List<ParkingSpace> selectByAreaId(Long areaId);

    @Select("SELECT * FROM parking_space WHERE area_id = #{areaId} AND space_no = #{spaceNo} AND deleted = 0")
    ParkingSpace selectByAreaAndNo(@Param("areaId") Long areaId, @Param("spaceNo") String spaceNo);

    @Select("SELECT * FROM parking_space WHERE area_id = #{areaId} AND space_no = #{spaceNo} AND deleted = 1")
    ParkingSpace selectDeletedByAreaAndNo(@Param("areaId") Long areaId, @Param("spaceNo") String spaceNo);

    @Select("SELECT space_no FROM parking_space WHERE area_id = #{areaId} AND deleted = 0")
    List<String> selectNosByArea(Long areaId);

    @Insert("INSERT INTO parking_space (lot_id, area_id, space_no, space_type, status, x_coordinate, y_coordinate, " +
            "width, height, near_elevator, position_desc, node_code, sensor_id, camera_id, occupied_plate, rev, deleted, remark) " +
            "VALUES (#{lotId}, #{areaId}, #{spaceNo}, #{spaceType}, #{status}, #{xCoordinate}, #{yCoordinate}, " +
            "#{width}, #{height}, #{nearElevator}, #{positionDesc}, #{nodeCode}, #{sensorId}, #{cameraId}, " +
            "#{occupiedPlate}, #{rev}, #{deleted}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParkingSpace space);

    @Update("UPDATE parking_space SET lot_id = #{lotId}, area_id = #{areaId}, space_no = #{spaceNo}, " +
            "space_type = #{spaceType}, x_coordinate = #{xCoordinate}, y_coordinate = #{yCoordinate}, " +
            "width = #{width}, height = #{height}, near_elevator = #{nearElevator}, position_desc = #{positionDesc}, " +
            "node_code = #{nodeCode}, sensor_id = #{sensorId}, camera_id = #{cameraId}, rev = #{rev}, " +
            "remark = #{remark} WHERE id = #{id}")
    int update(ParkingSpace space);

    /** 恢复被软删的同编号车位（避免撞 uk_space 唯一键） */
    @Update("UPDATE parking_space SET deleted = 0, status = #{status}, space_type = #{spaceType}, " +
            "x_coordinate = #{xCoordinate}, y_coordinate = #{yCoordinate}, width = #{width}, height = #{height}, " +
            "near_elevator = #{nearElevator}, position_desc = #{positionDesc}, node_code = #{nodeCode}, rev = #{rev}, " +
            "remark = #{remark} WHERE id = #{id}")
    int restore(ParkingSpace space);

    @Update("UPDATE parking_space SET status = #{status}, occupied_plate = #{occupiedPlate} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("occupiedPlate") String occupiedPlate);

    @Update("UPDATE parking_space SET occupied_plate = #{plate} WHERE id = #{id}")
    int bindVehicle(@Param("id") Long id, @Param("plate") String plate);

    @Update("UPDATE parking_space SET deleted = 1, rev = #{rev} WHERE id = #{id}")
    int softDelete(@Param("id") Long id, @Param("rev") long rev);

    @Update("UPDATE parking_space SET node_code = #{nodeCode}, rev = #{rev} WHERE id = #{id}")
    int updateNodeCode(@Param("id") Long id, @Param("nodeCode") String nodeCode, @Param("rev") long rev);

    /** 清空楼层内所有车位的节点绑定（路网整体替换前调用） */
    @Update("UPDATE parking_space SET node_code = NULL, rev = #{rev} WHERE area_id = #{areaId} AND deleted = 0")
    int clearNodeCodeByArea(@Param("areaId") Long areaId, @Param("rev") long rev);

    @Select("SELECT COUNT(*) FROM parking_space WHERE lot_id = #{lotId} AND deleted = 0")
    long countByLot(Long lotId);

    @Select("SELECT COUNT(*) FROM parking_space WHERE area_id = #{areaId} AND deleted = 0")
    long countByArea(Long areaId);

    @Select("SELECT COUNT(*) FROM parking_space WHERE lot_id = #{lotId} AND status = 'FREE' AND deleted = 0")
    long countFreeByLot(Long lotId);

    @Select("SELECT status, COUNT(*) AS cnt FROM parking_space WHERE lot_id = #{lotId} AND deleted = 0 GROUP BY status")
    List<Map<String, Object>> countGroupByStatus(Long lotId);

    @Select("SELECT a.area_name AS areaName, COUNT(s.id) AS total, " +
            "SUM(CASE WHEN s.status = 'FREE' THEN 1 ELSE 0 END) AS free " +
            "FROM parking_space s LEFT JOIN parking_area a ON s.area_id = a.id " +
            "WHERE s.lot_id = #{lotId} AND s.deleted = 0 GROUP BY s.area_id, a.area_name")
    List<Map<String, Object>> statByArea(Long lotId);

    @Select("SELECT * FROM parking_space WHERE lot_id = #{lotId} AND status = 'FREE' AND deleted = 0 ORDER BY id LIMIT #{limit}")
    List<ParkingSpace> selectFreeSpaces(@Param("lotId") Long lotId, @Param("limit") int limit);

    @Select("SELECT * FROM parking_space WHERE occupied_plate = #{plate} AND status = 'OCCUPIED' AND deleted = 0 ORDER BY id DESC LIMIT 1")
    ParkingSpace selectByOccupiedPlate(String plate);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_space WHERE deleted = 0" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long countAll(@Param("lotIds") List<Long> lotIds);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_space WHERE status = 'FREE' AND deleted = 0" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long countAllFree(@Param("lotIds") List<Long> lotIds);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_space WHERE status = 'OCCUPIED' AND deleted = 0" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long countAllOccupied(@Param("lotIds") List<Long> lotIds);

    /** 状态包指纹：行数 + 最后更新时间，用于 ETag / 304 */
    @Select("SELECT COUNT(*) AS total, MAX(update_time) AS lastUpdate FROM parking_space WHERE deleted = 0")
    Map<String, Object> statusFingerprint();

    /** 已软删车位的对外主键，用于 removed.spaceIds 墓碑 */
    @Select("SELECT CONCAT(l.lot_code, '_', COALESCE(NULLIF(a.area_code, ''), a.floor_no), '_', s.space_no) AS id " +
            "FROM parking_space s JOIN parking_lot l ON s.lot_id = l.id " +
            "LEFT JOIN parking_area a ON s.area_id = a.id " +
            "WHERE s.deleted = 1 AND l.lot_code IS NOT NULL AND l.lot_code <> ''")
    List<String> selectDeletedSpotIds();
}
