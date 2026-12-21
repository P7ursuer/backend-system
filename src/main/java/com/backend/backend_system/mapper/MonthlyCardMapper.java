package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.MonthlyCard;
import org.apache.ibatis.annotations.*;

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
            "AND end_time > NOW() ORDER BY id DESC LIMIT 1")
    MonthlyCard findActiveByPlate(String plateNo);

    @Insert("INSERT INTO monthly_card (vehicle_id, plate_no, card_type, lot_ids, start_time, end_time, price, status) " +
            "VALUES (#{vehicleId}, #{plateNo}, #{cardType}, #{lotIds}, #{startTime}, #{endTime}, #{price}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MonthlyCard card);

    @Update("UPDATE monthly_card SET plate_no = #{plateNo}, card_type = #{cardType}, lot_ids = #{lotIds}, " +
            "start_time = #{startTime}, end_time = #{endTime}, price = #{price}, status = #{status} WHERE id = #{id}")
    int update(MonthlyCard card);

    @Delete("DELETE FROM monthly_card WHERE id = #{id}")
    int deleteById(Long id);
}
