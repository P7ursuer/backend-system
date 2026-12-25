package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ParkingArea;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ParkingAreaMapper {

    @Select("<script>" +
            "SELECT * FROM parking_area WHERE deleted = 0" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='areaName != null and areaName != \"\"'> AND area_name LIKE CONCAT('%', #{areaName}, '%')</if>" +
            " ORDER BY sort ASC, id ASC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingArea> selectPage(@Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
                                 @Param("areaName") String areaName,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_area WHERE deleted = 0" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='areaName != null and areaName != \"\"'> AND area_name LIKE CONCAT('%', #{areaName}, '%')</if>" +
            "</script>")
    long count(@Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
               @Param("areaName") String areaName);

    @Select("SELECT * FROM parking_area WHERE id = #{id} AND deleted = 0")
    ParkingArea findById(Long id);

    @Select("SELECT * FROM parking_area WHERE lot_id = #{lotId} AND deleted = 0 ORDER BY sort ASC")
    List<ParkingArea> selectByLotId(Long lotId);

    @Select("SELECT * FROM parking_area WHERE id = #{id}")
    ParkingArea findByIdIncludeDeleted(Long id);

    @Select("SELECT area_code FROM parking_area WHERE lot_id = #{lotId} AND deleted = 1 AND area_code IS NOT NULL")
    List<String> selectDeletedCodes(Long lotId);

    @Insert("INSERT INTO parking_area (lot_id, area_name, area_code, floor_no, image_url, map_url, " +
            "plan_width_px, plan_height_px, meters_per_px, entry_node_code, exit_node_code, nav_status, rev, deleted, " +
            "sort, remark) VALUES (#{lotId}, #{areaName}, #{areaCode}, #{floorNo}, #{imageUrl}, #{mapUrl}, " +
            "#{planWidthPx}, #{planHeightPx}, #{metersPerPx}, #{entryNodeCode}, #{exitNodeCode}, #{navStatus}, " +
            "#{rev}, #{deleted}, #{sort}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParkingArea area);

    @Update("UPDATE parking_area SET lot_id = #{lotId}, area_name = #{areaName}, area_code = #{areaCode}, " +
            "floor_no = #{floorNo}, image_url = #{imageUrl}, map_url = #{mapUrl}, plan_width_px = #{planWidthPx}, " +
            "plan_height_px = #{planHeightPx}, meters_per_px = #{metersPerPx}, entry_node_code = #{entryNodeCode}, " +
            "exit_node_code = #{exitNodeCode}, nav_status = #{navStatus}, rev = #{rev}, sort = #{sort}, " +
            "remark = #{remark} WHERE id = #{id}")
    int update(ParkingArea area);

    /** 平面图与比例尺标定 */
    @Update("UPDATE parking_area SET image_url = #{imageUrl}, plan_width_px = #{planWidthPx}, " +
            "plan_height_px = #{planHeightPx}, meters_per_px = #{metersPerPx}, entry_node_code = #{entryNodeCode}, " +
            "exit_node_code = #{exitNodeCode}, rev = #{rev} WHERE id = #{id} AND deleted = 0")
    int updatePlan(ParkingArea area);

    @Update("UPDATE parking_area SET nav_status = #{navStatus}, rev = #{rev} WHERE id = #{id} AND deleted = 0")
    int updateNavStatus(@Param("id") Long id, @Param("navStatus") String navStatus, @Param("rev") long rev);

    @Update("UPDATE parking_area SET rev = #{rev} WHERE id = #{id} AND deleted = 0")
    int touchRev(@Param("id") Long id, @Param("rev") long rev);

    @Update("UPDATE parking_area SET deleted = 1, rev = #{rev} WHERE id = #{id}")
    int softDelete(@Param("id") Long id, @Param("rev") long rev);
}
