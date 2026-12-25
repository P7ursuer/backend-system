package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.MonthlyCardRenewRecord;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MonthlyCardRenewRecordMapper {

    @Insert("INSERT INTO monthly_card_renew_record (card_id, plate_no, amount, period_start, period_end, " +
            "source, status, pay_channel, remark) VALUES (#{cardId}, #{plateNo}, #{amount}, #{periodStart}, " +
            "#{periodEnd}, #{source}, #{status}, #{payChannel}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MonthlyCardRenewRecord record);

    @Select("<script>" +
            "SELECT * FROM monthly_card_renew_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<MonthlyCardRenewRecord> selectPage(@Param("plateNo") String plateNo, @Param("status") String status,
                                            @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM monthly_card_renew_record WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='status != null and status != \"\"'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM monthly_card_renew_record " +
            "WHERE card_id = #{cardId} AND period_start = #{periodStart} AND status = #{status}")
    long countByPeriod(@Param("cardId") Long cardId, @Param("periodStart") LocalDateTime periodStart,
                       @Param("status") String status);
}
