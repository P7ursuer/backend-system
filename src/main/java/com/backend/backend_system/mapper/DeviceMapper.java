package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.Device;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface DeviceMapper {

    @Select("<script>" +
            "SELECT * FROM device WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='deviceType != null and deviceType != \"\"'> AND device_type = #{deviceType}</if>" +
            "<if test='deviceName != null and deviceName != \"\"'> AND device_name LIKE CONCAT('%', #{deviceName}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<Device> selectPage(@Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
                            @Param("deviceType") String deviceType,
                            @Param("deviceName") String deviceName, @Param("status") String status,
                            @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM device WHERE 1 = 1" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='deviceType != null and deviceType != \"\"'> AND device_type = #{deviceType}</if>" +
            "<if test='deviceName != null and deviceName != \"\"'> AND device_name LIKE CONCAT('%', #{deviceName}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
               @Param("deviceType") String deviceType,
               @Param("deviceName") String deviceName, @Param("status") String status);

    @Select("SELECT * FROM device WHERE id = #{id}")
    Device findById(Long id);

    @Select("SELECT * FROM device WHERE device_type = 'GATE'")
    List<Device> selectGates();

    @Select("<script>" +
            "SELECT COUNT(*) FROM device WHERE status = 'ONLINE'" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long countOnline(@Param("lotIds") List<Long> lotIds);

    @Select("<script>" +
            "SELECT COUNT(*) FROM device WHERE 1 = 1" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long countAll(@Param("lotIds") List<Long> lotIds);

    @Insert("INSERT INTO device (lot_id, device_type, device_name, device_no, entrance_exit, ip, protocol, " +
            "bind_space_id, status, remark) VALUES (#{lotId}, #{deviceType}, #{deviceName}, #{deviceNo}, " +
            "#{entranceExit}, #{ip}, #{protocol}, #{bindSpaceId}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Device device);

    @Update("UPDATE device SET lot_id = #{lotId}, device_type = #{deviceType}, device_name = #{deviceName}, " +
            "device_no = #{deviceNo}, entrance_exit = #{entranceExit}, ip = #{ip}, protocol = #{protocol}, " +
            "bind_space_id = #{bindSpaceId}, remark = #{remark} WHERE id = #{id}")
    int update(Device device);

    @Delete("DELETE FROM device WHERE id = #{id}")
    int deleteById(Long id);

    @Update("UPDATE device SET status = #{status}, last_heartbeat_time = #{time} WHERE id = #{id}")
    int heartbeat(@Param("id") Long id, @Param("status") String status, @Param("time") LocalDateTime time);

    @Update("UPDATE device SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
