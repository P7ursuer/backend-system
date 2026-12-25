package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ParkingLot;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ParkingLotMapper {

    @Select("<script>" +
            "SELECT * FROM parking_lot WHERE deleted = 0" +
            "<if test='lotName != null and lotName != \"\"'> AND lot_name LIKE CONCAT('%', #{lotName}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingLot> selectPage(@Param("lotName") String lotName, @Param("status") Integer status,
                                @Param("lotIds") List<Long> lotIds,
                                @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_lot WHERE deleted = 0" +
            "<if test='lotName != null and lotName != \"\"'> AND lot_name LIKE CONCAT('%', #{lotName}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long count(@Param("lotName") String lotName, @Param("status") Integer status,
               @Param("lotIds") List<Long> lotIds);

    @Select("SELECT * FROM parking_lot WHERE id = #{id} AND deleted = 0")
    ParkingLot findById(Long id);

    @Select("<script>" +
            "SELECT * FROM parking_lot WHERE deleted = 0" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            " ORDER BY id" +
            "</script>")
    List<ParkingLot> selectAll(@Param("lotIds") List<Long> lotIds);

    /** 按车场编码查询（移动端对外使用 lot_code） */
    @Select("SELECT * FROM parking_lot WHERE lot_code = #{lotCode} AND deleted = 0")
    ParkingLot findByCode(String lotCode);

    /** 移动端可见车场：已配置编码且运营中 */
    @Select("SELECT * FROM parking_lot WHERE lot_code IS NOT NULL AND lot_code <> '' AND status = 0 AND deleted = 0 ORDER BY id")
    List<ParkingLot> selectAppLots();

    /** 全局配置版本下需要下发的车场（全量：未删除） */
    @Select("SELECT * FROM parking_lot WHERE lot_code IS NOT NULL AND lot_code <> '' AND deleted = 0 ORDER BY id")
    List<ParkingLot> selectConfigLots();

    /** 已删除车场编码，用于 removed 墓碑 */
    @Select("SELECT lot_code FROM parking_lot WHERE deleted = 1 AND lot_code IS NOT NULL AND lot_code <> ''")
    List<String> selectDeletedCodes();

    @Insert("INSERT INTO parking_lot (lot_code, lot_name, address, longitude, latitude, business_hours, total_spaces, " +
            "contact_phone, image_url, price_description, tags, entrance_name, geo_fence_meters, entry_floor_id, " +
            "nav_enabled, rev, deleted, status, remark) VALUES (#{lotCode}, #{lotName}, #{address}, #{longitude}, " +
            "#{latitude}, #{businessHours}, #{totalSpaces}, #{contactPhone}, #{imageUrl}, #{priceDescription}, #{tags}, " +
            "#{entranceName}, #{geoFenceMeters}, #{entryFloorId}, #{navEnabled}, #{rev}, #{deleted}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParkingLot lot);

    @Update("UPDATE parking_lot SET lot_code = #{lotCode}, lot_name = #{lotName}, address = #{address}, " +
            "longitude = #{longitude}, latitude = #{latitude}, business_hours = #{businessHours}, total_spaces = #{totalSpaces}, " +
            "contact_phone = #{contactPhone}, image_url = #{imageUrl}, price_description = #{priceDescription}, " +
            "tags = #{tags}, entrance_name = #{entranceName}, geo_fence_meters = #{geoFenceMeters}, " +
            "entry_floor_id = #{entryFloorId}, nav_enabled = #{navEnabled}, rev = #{rev}, status = #{status}, " +
            "remark = #{remark} WHERE id = #{id}")
    int update(ParkingLot lot);

    /** 只更新 App 展示配置，避免覆盖档案字段 */
    @Update("UPDATE parking_lot SET price_description = #{priceDescription}, tags = #{tags}, " +
            "entrance_name = #{entranceName}, geo_fence_meters = #{geoFenceMeters}, entry_floor_id = #{entryFloorId}, " +
            "nav_enabled = #{navEnabled}, rev = #{rev} WHERE id = #{id} AND deleted = 0")
    int updateAppProfile(ParkingLot lot);

    @Update("UPDATE parking_lot SET deleted = 1, rev = #{rev} WHERE id = #{id}")
    int softDelete(@Param("id") Long id, @Param("rev") long rev);

    /** 楼层发布后开启车场室内导航，并在未指定时补入口楼层 */
    @Update("UPDATE parking_lot SET nav_enabled = 1, " +
            "entry_floor_id = COALESCE(entry_floor_id, #{entryFloorId}), rev = #{rev} " +
            "WHERE id = #{id} AND deleted = 0")
    int touchNavEnabled(@Param("id") Long id, @Param("entryFloorId") String entryFloorId, @Param("rev") long rev);
}
