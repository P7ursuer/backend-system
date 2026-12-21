package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ParkingOrder;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface ParkingOrderMapper {

    @Select("<script>" +
            "SELECT * FROM parking_order WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='payStatus != null and payStatus != \"\"'> AND pay_status = #{payStatus}</if>" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingOrder> selectPage(@Param("plateNo") String plateNo, @Param("payStatus") String payStatus,
                                  @Param("lotId") Long lotId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_order WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='payStatus != null and payStatus != \"\"'> AND pay_status = #{payStatus}</if>" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("payStatus") String payStatus, @Param("lotId") Long lotId);

    @Select("SELECT * FROM parking_order WHERE id = #{id}")
    ParkingOrder findById(Long id);

    @Select("SELECT * FROM parking_order WHERE order_no = #{orderNo}")
    ParkingOrder findByOrderNo(String orderNo);

    @Select("SELECT * FROM parking_order WHERE plate_no = #{plateNo} AND pay_status = 'UNPAID' " +
            "ORDER BY entrance_time DESC LIMIT 1")
    ParkingOrder findUnpaidByPlate(String plateNo);

    @Insert("INSERT INTO parking_order (order_no, lot_id, plate_no, vehicle_id, entrance_time, exit_time, " +
            "parking_minutes, fee_amount, discount_amount, pay_amount, pay_status, pay_channel, pay_time, " +
            "exit_device_id, entrance_record_id, remark) VALUES (#{orderNo}, #{lotId}, #{plateNo}, #{vehicleId}, " +
            "#{entranceTime}, #{exitTime}, #{parkingMinutes}, #{feeAmount}, #{discountAmount}, #{payAmount}, " +
            "#{payStatus}, #{payChannel}, #{payTime}, #{exitDeviceId}, #{entranceRecordId}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParkingOrder order);

    @Update("UPDATE parking_order SET exit_time = #{exitTime}, parking_minutes = #{parkingMinutes}, " +
            "fee_amount = #{feeAmount}, discount_amount = #{discountAmount}, pay_amount = #{payAmount}, " +
            "pay_status = #{payStatus} WHERE id = #{id}")
    int updateOnExit(ParkingOrder order);

    @Update("UPDATE parking_order SET pay_status = 'PAID', pay_channel = #{payChannel}, pay_time = #{payTime}, " +
            "pay_amount = #{payAmount} WHERE order_no = #{orderNo} AND pay_status = 'UNPAID'")
    int markPaid(@Param("orderNo") String orderNo, @Param("payChannel") String payChannel,
                 @Param("payTime") java.time.LocalDateTime payTime, @Param("payAmount") BigDecimal payAmount);

    @Update("UPDATE parking_order SET pay_status = 'REFUNDED' WHERE order_no = #{orderNo}")
    int markRefunded(String orderNo);

    // ---- 看板统计 ----
    @Select("SELECT COUNT(*) FROM parking_order WHERE DATE(entrance_time) = CURDATE()")
    long countTodayOrders();

    @Select("SELECT IFNULL(SUM(pay_amount), 0) FROM parking_order WHERE pay_status = 'PAID' AND DATE(pay_time) = CURDATE()")
    BigDecimal sumTodayIncome();

    @Select("SELECT COUNT(*) FROM parking_order WHERE pay_status = 'UNPAID' AND exit_time IS NOT NULL")
    long countUnpaid();

    @Select("SELECT IFNULL(SUM(pay_amount), 0) FROM parking_order WHERE pay_status = 'PAID' AND DATE(pay_time) = #{day}")
    BigDecimal sumIncomeByDay(String day);

    @Select("SELECT DATE(pay_time) AS day, IFNULL(SUM(pay_amount), 0) AS amount, COUNT(*) AS cnt " +
            "FROM parking_order WHERE pay_status = 'PAID' AND pay_time >= #{start} AND pay_time <= #{end} " +
            "GROUP BY DATE(pay_time) ORDER BY day")
    List<Map<String, Object>> incomeTrend(@Param("start") String start, @Param("end") String end);
}
