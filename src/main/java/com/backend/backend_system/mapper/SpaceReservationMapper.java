package com.backend.backend_system.mapper;

import com.backend.backend_system.dto.AdminReservationDto;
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

    /** 确认入场：标记到场并记录车牌、进出记录与时间 */
    @Update("UPDATE space_reservation SET status = 'ARRIVED', arrived_at = COALESCE(arrived_at, #{time}), " +
            "entry_record_id = #{recordId}, entry_plate_no = #{plateNo}, entry_time = #{time} WHERE id = #{id}")
    int markEntered(@Param("id") String id, @Param("plateNo") String plateNo,
                    @Param("recordId") Long recordId, @Param("time") LocalDateTime time);

    @Update("UPDATE space_reservation SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND expires_at <= NOW()")
    int expireActive();

    @Select("SELECT * FROM space_reservation WHERE status = 'ACTIVE' AND expires_at <= NOW()")
    List<SpaceReservation> selectExpiredActive();

    /** 已到达但从未确认入场的预约：超时后同样需要释放，否则车位会被长期占住 */
    @Update("UPDATE space_reservation SET status = 'EXPIRED' WHERE status = 'ARRIVED' " +
            "AND entry_record_id IS NULL AND expires_at <= NOW()")
    int expireArrivedWithoutEntry();

    @Select("SELECT * FROM space_reservation WHERE status = 'ARRIVED' " +
            "AND entry_record_id IS NULL AND expires_at <= NOW()")
    List<SpaceReservation> selectExpiredArrivedWithoutEntry();

    @Select("<script>" +
            "SELECT r.id, r.user_id AS userId, u.phone AS phone, u.nickname AS nickname, " +
            "r.lot_id AS lotId, r.lot_name AS lotName, r.area_id AS areaId, r.floor_name AS floorName, " +
            "r.space_id AS spaceId, r.space_no AS spaceNo, r.status AS status, " +
            "r.created_at AS createdAt, r.expires_at AS expiresAt, r.arrived_at AS arrivedAt " +
            "FROM space_reservation r LEFT JOIN app_user u ON r.user_id = u.id WHERE 1 = 1" +
            "<if test='status != null and status != \"\"'> AND r.status = #{status}</if>" +
            "<if test='lotId != null'> AND r.lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND r.lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='phone != null and phone != \"\"'> AND u.phone LIKE CONCAT('%', #{phone}, '%')</if>" +
            " ORDER BY r.created_at DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<AdminReservationDto> selectAdminPage(@Param("status") String status, @Param("lotId") Long lotId,
                                              @Param("lotIds") List<Long> lotIds,
                                              @Param("phone") String phone,
                                              @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM space_reservation r LEFT JOIN app_user u ON r.user_id = u.id WHERE 1 = 1" +
            "<if test='status != null and status != \"\"'> AND r.status = #{status}</if>" +
            "<if test='lotId != null'> AND r.lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND r.lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "<if test='phone != null and phone != \"\"'> AND u.phone LIKE CONCAT('%', #{phone}, '%')</if>" +
            "</script>")
    long countAdmin(@Param("status") String status, @Param("lotId") Long lotId,
                    @Param("lotIds") List<Long> lotIds, @Param("phone") String phone);
}
