package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.MonthlyCard;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MonthlyCardMapper {

    @Select("<script>" +
            "SELECT * FROM monthly_card WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<MonthlyCard> selectPage(@Param("plateNo") String plateNo, @Param("status") String status,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM monthly_card WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("status") String status);

    @Select("SELECT * FROM monthly_card WHERE id = #{id}")
    MonthlyCard findById(Long id);

    @Select("SELECT * FROM monthly_card WHERE plate_no = #{plateNo} AND status = 'ACTIVE' " +
            "AND (start_time IS NULL OR start_time <= NOW()) AND end_time > NOW() " +
            "ORDER BY id DESC LIMIT 1")
    MonthlyCard findActiveByPlate(String plateNo);

    /** App「我的月卡」：按车主绑定车牌批量查询 */
    @Select("<script>" +
            "SELECT * FROM monthly_card WHERE plate_no IN " +
            "<foreach collection='plates' item='plate' open='(' separator=',' close=')'>#{plate}</foreach>" +
            " ORDER BY id DESC" +
            "</script>")
    List<MonthlyCard> selectByPlates(@Param("plates") List<String> plates);

    @Insert("INSERT INTO monthly_card (vehicle_id, plate_no, card_type, lot_ids, start_time, end_time, price, status, auto_renew) " +
            "VALUES (#{vehicleId}, #{plateNo}, #{cardType}, #{lotIds}, #{startTime}, #{endTime}, #{price}, #{status}, #{autoRenew})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MonthlyCard card);

    @Update("UPDATE monthly_card SET plate_no = #{plateNo}, card_type = #{cardType}, lot_ids = #{lotIds}, " +
            "start_time = #{startTime}, end_time = #{endTime}, price = #{price}, status = #{status}, " +
            "auto_renew = #{autoRenew} WHERE id = #{id}")
    int update(MonthlyCard card);

    @Delete("DELETE FROM monthly_card WHERE id = #{id}")
    int deleteById(Long id);

    // ------------------------------------------------------------ 续费与到期

    /** 开启自动续费且到期时间落在续费窗口内的月卡 */
    @Select("SELECT * FROM monthly_card WHERE status = 'ACTIVE' AND auto_renew = 1 " +
            "AND end_time IS NOT NULL AND end_time BETWEEN #{earliest} AND #{deadline} ORDER BY end_time ASC")
    List<MonthlyCard> selectAutoRenewDue(@Param("earliest") LocalDateTime earliest,
                                         @Param("deadline") LocalDateTime deadline);

    /** 到期时间落在窗口内的月卡（含未开启自动续费的），用于给车主推送到期提醒 */
    @Select("SELECT * FROM monthly_card WHERE status IN ('ACTIVE', 'EXPIRED') " +
            "AND end_time IS NOT NULL AND end_time BETWEEN #{earliest} AND #{deadline} ORDER BY end_time ASC")
    List<MonthlyCard> selectEndingBetween(@Param("earliest") LocalDateTime earliest,
                                          @Param("deadline") LocalDateTime deadline);

    /** 延长期限：以原到期时间做乐观校验，避免并发重复续费把期限叠加两次 */
    @Update("UPDATE monthly_card SET end_time = #{newEnd}, status = 'ACTIVE' WHERE id = #{id} " +
            "AND (end_time = #{oldEnd} OR (end_time IS NULL AND #{oldEnd} IS NULL))")
    int extendEndTime(@Param("id") Long id, @Param("oldEnd") LocalDateTime oldEnd,
                      @Param("newEnd") LocalDateTime newEnd);

    @Update("UPDATE monthly_card SET status = 'EXPIRED' " +
            "WHERE status = 'ACTIVE' AND end_time IS NOT NULL AND end_time <= #{now}")
    int expireOverdue(@Param("now") LocalDateTime now);

    @Update("UPDATE monthly_card SET auto_renew = #{enabled} WHERE id = #{id}")
    int updateAutoRenew(@Param("id") Long id, @Param("enabled") Integer enabled);
}
