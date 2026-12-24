package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.IndoorLandmark;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface IndoorLandmarkMapper {

    @Select("SELECT * FROM indoor_landmark WHERE area_id = #{areaId} AND deleted = 0 ORDER BY id")
    List<IndoorLandmark> selectByAreaId(Long areaId);

    @Insert("INSERT INTO indoor_landmark (area_id, type, x, y, width, height, label, rev, deleted) " +
            "VALUES (#{areaId}, #{type}, #{x}, #{y}, #{width}, #{height}, #{label}, #{rev}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(IndoorLandmark landmark);

    @Delete("DELETE FROM indoor_landmark WHERE area_id = #{areaId}")
    int deleteByAreaId(Long areaId);

    @Select("SELECT COUNT(*) FROM indoor_landmark WHERE area_id = #{areaId} AND type = #{type} AND deleted = 0")
    long countByAreaAndType(@Param("areaId") Long areaId, @Param("type") String type);
}
