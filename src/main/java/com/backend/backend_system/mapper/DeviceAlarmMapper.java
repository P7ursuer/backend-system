package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.DeviceAlarm;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DeviceAlarmMapper {

    @Select("<script>" +
            "SELECT * FROM device_alarm WHERE 1 = 1" +
            "<if test='deviceId != null'> AND device_id = #{deviceId}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<DeviceAlarm> selectPage(@Param("deviceId") Long deviceId, @Param("status") String status,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM device_alarm WHERE 1 = 1" +
            "<if test='deviceId != null'> AND device_id = #{deviceId}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("deviceId") Long deviceId, @Param("status") String status);

    @Insert("INSERT INTO device_alarm (device_id, alarm_type, alarm_content, status) " +
            "VALUES (#{deviceId}, #{alarmType}, #{alarmContent}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DeviceAlarm alarm);

    @Update("UPDATE device_alarm SET status = 'PROCESSED', process_by = #{processBy}, " +
            "process_time = NOW(), process_result = #{processResult} WHERE id = #{id}")
    int process(@Param("id") Long id, @Param("processBy") String processBy, @Param("processResult") String processResult);
}
