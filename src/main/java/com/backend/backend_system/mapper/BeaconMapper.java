package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.Beacon;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BeaconMapper {

    @Select("<script>" +
            "SELECT b.*, a.area_name AS areaName, l.lot_name AS lotName, l.id AS lotId " +
            "FROM beacon b LEFT JOIN parking_area a ON b.area_id = a.id " +
            "LEFT JOIN parking_lot l ON a.lot_id = l.id " +
            "WHERE b.deleted = 0" +
            "<if test='lotId != null'> AND l.id = #{lotId}</if>" +
            "<if test='areaId != null'> AND b.area_id = #{areaId}</if>" +
            "<if test='status != null and status != \"\"'> AND b.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (b.uuid LIKE CONCAT('%', #{keyword}, '%') " +
            "OR CAST(b.major AS CHAR) LIKE CONCAT('%', #{keyword}, '%') " +
            "OR CAST(b.minor AS CHAR) LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            " ORDER BY b.area_id, b.id LIMIT #{offset}, #{limit}" +
            "</script>")
    List<Beacon> selectPage(@Param("lotId") Long lotId, @Param("areaId") Long areaId,
                            @Param("status") String status,
                            @Param("keyword") String keyword,
                            @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM beacon b LEFT JOIN parking_area a ON b.area_id = a.id " +
            "WHERE b.deleted = 0" +
            "<if test='lotId != null'> AND a.lot_id = #{lotId}</if>" +
            "<if test='areaId != null'> AND b.area_id = #{areaId}</if>" +
            "<if test='status != null and status != \"\"'> AND b.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (b.uuid LIKE CONCAT('%', #{keyword}, '%') " +
            "OR CAST(b.major AS CHAR) LIKE CONCAT('%', #{keyword}, '%') " +
            "OR CAST(b.minor AS CHAR) LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "</script>")
    long count(@Param("lotId") Long lotId, @Param("areaId") Long areaId,
               @Param("status") String status, @Param("keyword") String keyword);

    @Select("SELECT * FROM beacon WHERE id = #{id} AND deleted = 0")
    Beacon findById(Long id);

    @Select("SELECT * FROM beacon WHERE area_id = #{areaId} AND deleted = 0 ORDER BY id")
    List<Beacon> selectByAreaId(Long areaId);

    @Select("SELECT * FROM beacon WHERE uuid = #{uuid} AND major = #{major} AND minor = #{minor}")
    Beacon findByKey(@Param("uuid") String uuid, @Param("major") int major, @Param("minor") int minor);

    @Insert("INSERT INTO beacon (area_id, uuid, major, minor, x, y, tx_power, install_height, battery, status, " +
            "last_seen_time, rev, deleted) VALUES (#{areaId}, #{uuid}, #{major}, #{minor}, #{x}, #{y}, #{txPower}, " +
            "#{installHeight}, #{battery}, #{status}, #{lastSeenTime}, #{rev}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Beacon beacon);

    @Update("UPDATE beacon SET area_id = #{areaId}, uuid = #{uuid}, major = #{major}, minor = #{minor}, x = #{x}, " +
            "y = #{y}, tx_power = #{txPower}, install_height = #{installHeight}, battery = #{battery}, " +
            "status = #{status}, rev = #{rev} WHERE id = #{id}")
    int update(Beacon beacon);

    /** 恢复被软删的同 UUID/Major/Minor 信标，避免撞 uk_beacon */
    @Update("UPDATE beacon SET area_id = #{areaId}, x = #{x}, y = #{y}, tx_power = #{txPower}, " +
            "install_height = #{installHeight}, battery = #{battery}, status = #{status}, deleted = 0, rev = #{rev} " +
            "WHERE id = #{id}")
    int restore(Beacon beacon);

    @Update("UPDATE beacon SET deleted = 1, rev = #{rev} WHERE id = #{id}")
    int softDelete(@Param("id") Long id, @Param("rev") long rev);

    @Select("SELECT CONCAT(uuid, '/', major, '/', minor) FROM beacon WHERE deleted = 1")
    List<String> selectDeletedKeys();
}
