package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.IndoorNode;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface IndoorNodeMapper {

    @Select("SELECT * FROM indoor_node WHERE area_id = #{areaId} AND deleted = 0 ORDER BY id")
    List<IndoorNode> selectByAreaId(Long areaId);

    @Select("SELECT * FROM indoor_node WHERE area_id = #{areaId} AND node_code = #{nodeCode} AND deleted = 0")
    IndoorNode findByAreaAndCode(@Param("areaId") Long areaId, @Param("nodeCode") String nodeCode);

    @Insert("INSERT INTO indoor_node (area_id, node_code, node_type, x, y, space_id, label, rev, deleted) " +
            "VALUES (#{areaId}, #{nodeCode}, #{nodeType}, #{x}, #{y}, #{spaceId}, #{label}, #{rev}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(IndoorNode node);

    @Delete("DELETE FROM indoor_node WHERE area_id = #{areaId}")
    int deleteByAreaId(Long areaId);

    @Select("SELECT node_code FROM indoor_node WHERE area_id = #{areaId}")
    List<String> selectAllCodes(Long areaId);
}
