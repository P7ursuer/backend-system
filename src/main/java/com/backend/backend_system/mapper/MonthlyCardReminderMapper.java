package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.MonthlyCardReminder;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MonthlyCardReminderMapper {

    /** 即将到期：唯一键保证同一张卡同一到期时间只提醒一次 */
    @Insert("INSERT IGNORE INTO monthly_card_reminder (card_id, plate_no, remind_type, days_left, end_time, status) " +
            "SELECT id, plate_no, 'EXPIRING', DATEDIFF(end_time, NOW()), end_time, 'UNREAD' FROM monthly_card " +
            "WHERE status = 'ACTIVE' AND end_time IS NOT NULL AND end_time > NOW() " +
            "AND end_time <= DATE_ADD(NOW(), INTERVAL #{days} DAY)")
    int insertExpiring(@Param("days") int days);

    /** 已过期：仅对近一段时间内过期的月卡生成提醒，避免历史数据一次性刷屏 */
    @Insert("INSERT IGNORE INTO monthly_card_reminder (card_id, plate_no, remind_type, days_left, end_time, status) " +
            "SELECT id, plate_no, 'EXPIRED', DATEDIFF(end_time, NOW()), end_time, 'UNREAD' FROM monthly_card " +
            "WHERE status = 'EXPIRED' AND end_time IS NOT NULL AND end_time <= NOW() " +
            "AND end_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY)")
    int insertExpired(@Param("days") int days);

    @Select("<script>" +
            "SELECT * FROM monthly_card_reminder WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='remindType != null and remindType != \"\"'> AND remind_type = #{remindType}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY status ASC, end_time ASC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<MonthlyCardReminder> selectPage(@Param("plateNo") String plateNo, @Param("remindType") String remindType,
                                         @Param("status") String status,
                                         @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM monthly_card_reminder WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='remindType != null and remindType != \"\"'> AND remind_type = #{remindType}</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("remindType") String remindType,
               @Param("status") String status);

    @Select("SELECT COUNT(*) FROM monthly_card_reminder WHERE status = 'UNREAD'")
    long countUnread();

    @Select("SELECT * FROM monthly_card_reminder WHERE id = #{id}")
    MonthlyCardReminder findById(Long id);

    @Update("UPDATE monthly_card_reminder SET status = #{status}, handle_by = #{handleBy}, " +
            "handle_time = #{handleTime} WHERE id = #{id}")
    int markHandled(@Param("id") Long id, @Param("status") String status,
                    @Param("handleBy") String handleBy, @Param("handleTime") LocalDateTime handleTime);
}
