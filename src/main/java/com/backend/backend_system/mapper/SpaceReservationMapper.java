package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SpaceReservation;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SpaceReservationMapper {

    @Select("SELECT * FROM space_reservation WHERE id = #{id}")
    SpaceReservation findById(String id);

    @Select("SELECT * FROM space_reservation WHERE user_id = #{userId} " +
            "AND status = 'ACTIVE' AND expires_at > NOW() ORDER BY created_at DESC LIMIT 1")
    SpaceReservation findActiveByUser(Long userId);

    @Select("SELECT * FROM space_reservation WHERE space_id = #{spaceId} " +
            "AND status = 'ACTIVE' AND expires_at > NOW() LIMIT 1")
    SpaceReservation findActiveBySpace(Long spaceId);

    @Select("SELECT * FROM space_reservation WHERE status = 'ACTIVE' AND expires_at > NOW()")
    List<SpaceReservation> selectAllActive();

    @Select("SELECT * FROM space_reservation WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<SpaceReservation> selectByUser(@Param("userId") Long userId, @Param("limit") int limit);

    @Insert("INSERT INTO space_reservation (id, user_id, lot_id, area_id, space_id, lot_name, floor_name, " +
            "space_no, status, created_at, expires_at) VALUES (#{id}, #{userId}, #{lotId}, #{areaId}, #{spaceId}, " +
            "#{lotName}, #{floorName}, #{spaceNo}, #{status}, #{createdAt}, #{expiresAt})")
    int insert(SpaceReservation reservation);

    @Update("UPDATE space_reservation SET status = #{status}, arrived_at = #{arrivedAt} WHERE id = #{id}")
    int updateStatus(@Param("id") String id, @Param("status") String status,
                     @Param("arrivedAt") LocalDateTime arrivedAt);

    @Update("UPDATE space_reservation SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND expires_at <= NOW()")
    int expireActive();
}
