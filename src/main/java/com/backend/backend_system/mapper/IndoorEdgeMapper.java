package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.IndoorEdge;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface IndoorEdgeMapper {

    @Select("SELECT * FROM indoor_edge WHERE area_id = #{areaId} AND deleted = 0 ORDER BY id")
    List<IndoorEdge> selectByAreaId(Long areaId);

    @Insert("INSERT INTO indoor_edge (area_id, from_node_id, to_node_id, distance_m, rev, deleted) " +
            "VALUES (#{areaId}, #{fromNodeId}, #{toNodeId}, #{distanceM}, #{rev}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(IndoorEdge edge);

    @Delete("DELETE FROM indoor_edge WHERE area_id = #{areaId}")
    int deleteByAreaId(Long areaId);
}
