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
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingOrder> selectPage(@Param("plateNo") String plateNo, @Param("payStatus") String payStatus,
                                  @Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds,
                                  @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_order WHERE 1 = 1" +
            "<if test='plateNo != null and plateNo != \"\"'> AND plate_no LIKE CONCAT('%', #{plateNo}, '%')</if>" +
            "<if test='payStatus != null and payStatus != \"\"'> AND pay_status = #{payStatus}</if>" +
            "<if test='lotId != null'> AND lot_id = #{lotId}</if>" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long count(@Param("plateNo") String plateNo, @Param("payStatus") String payStatus,
               @Param("lotId") Long lotId, @Param("lotIds") List<Long> lotIds);

    @Select("SELECT * FROM parking_order WHERE id = #{id}")
    ParkingOrder findById(Long id);

    @Select("SELECT * FROM parking_order WHERE order_no = #{orderNo}")
    ParkingOrder findByOrderNo(String orderNo);

    @Select("SELECT * FROM parking_order WHERE plate_no = #{plateNo} AND pay_status = 'UNPAID' " +
            "ORDER BY entrance_time DESC LIMIT 1")
    ParkingOrder findUnpaidByPlate(String plateNo);

    /**
     * 查找某车场下该车牌尚未出场的订单。
     * 出场前预缴会把订单置为 PAID 但 exit_time 仍为空，因此这里不能过滤支付状态，
     * 否则预缴车辆出场时找不到订单、无法结算放行。
     */
    @Select("SELECT * FROM parking_order WHERE plate_no = #{plateNo} AND lot_id = #{lotId} " +
            "AND exit_time IS NULL AND pay_status <> 'CANCELLED' ORDER BY entrance_time DESC LIMIT 1")
    ParkingOrder findOpenByPlateAndLot(@Param("plateNo") String plateNo, @Param("lotId") Long lotId);

    /** App 缴费页：按车牌查询最近订单 */
    @Select("SELECT * FROM parking_order WHERE plate_no = #{plateNo} ORDER BY entrance_time DESC LIMIT #{limit}")
    List<ParkingOrder> selectRecentByPlate(@Param("plateNo") String plateNo, @Param("limit") int limit);

    /** 车辆仍在场内：最近一条未出场的订单（不论是否已预缴） */
    @Select("SELECT * FROM parking_order WHERE plate_no = #{plateNo} AND exit_time IS NULL " +
            "ORDER BY entrance_time DESC LIMIT 1")
    ParkingOrder findRunningByPlate(String plateNo);

    /** 后台减免：仅未支付订单可改优惠金额 */
    @Update("UPDATE parking_order SET discount_amount = #{discountAmount}, pay_amount = #{payAmount}, " +
            "remark = COALESCE(#{remark}, remark) WHERE id = #{id} AND pay_status = 'UNPAID'")
    int updateDiscount(@Param("id") Long id, @Param("discountAmount") BigDecimal discountAmount,
                       @Param("payAmount") BigDecimal payAmount, @Param("remark") String remark);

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

    /** 出场结算：回写出场时间、时长、金额与支付状态 */
    @Update("UPDATE parking_order SET exit_time = #{exitTime}, parking_minutes = #{parkingMinutes}, " +
            "fee_amount = #{feeAmount}, discount_amount = #{discountAmount}, pay_amount = #{payAmount}, " +
            "pay_status = #{payStatus}, pay_channel = #{payChannel}, pay_time = #{payTime}, " +
            "exit_device_id = #{exitDeviceId}, remark = #{remark} WHERE id = #{id}")
    int updateSettled(ParkingOrder order);

    @Update("UPDATE parking_order SET pay_status = 'PAID', pay_channel = #{payChannel}, pay_time = #{payTime}, " +
            "pay_amount = #{payAmount} WHERE order_no = #{orderNo} AND pay_status = 'UNPAID'")
    int markPaid(@Param("orderNo") String orderNo, @Param("payChannel") String payChannel,
                 @Param("payTime") java.time.LocalDateTime payTime, @Param("payAmount") BigDecimal payAmount);

    @Update("UPDATE parking_order SET pay_status = 'REFUNDED' WHERE order_no = #{orderNo}")
    int markRefunded(String orderNo);

    // ---- 看板统计 ----
    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_order WHERE DATE(entrance_time) = CURDATE()" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long countTodayOrders(@Param("lotIds") List<Long> lotIds);

    @Select("<script>" +
            "SELECT IFNULL(SUM(pay_amount), 0) FROM parking_order WHERE pay_status = 'PAID' AND DATE(pay_time) = CURDATE()" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    BigDecimal sumTodayIncome(@Param("lotIds") List<Long> lotIds);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_order WHERE pay_status = 'UNPAID' AND exit_time IS NOT NULL" +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            "</script>")
    long countUnpaid(@Param("lotIds") List<Long> lotIds);

    @Select("SELECT IFNULL(SUM(pay_amount), 0) FROM parking_order WHERE pay_status = 'PAID' AND DATE(pay_time) = #{day}")
    BigDecimal sumIncomeByDay(String day);

    @Select("<script>" +
            "SELECT DATE(pay_time) AS day, IFNULL(SUM(pay_amount), 0) AS amount, COUNT(*) AS cnt " +
            "FROM parking_order WHERE pay_status = 'PAID' AND pay_time &gt;= #{start} AND pay_time &lt;= #{end} " +
            "<if test='lotIds != null and lotIds.size() > 0'> AND lot_id IN " +
            "<foreach collection='lotIds' item='lotItem' open='(' separator=',' close=')'>#{lotItem}</foreach></if>" +
            " GROUP BY DATE(pay_time) ORDER BY day" +
            "</script>")
    List<Map<String, Object>> incomeTrend(@Param("start") String start, @Param("end") String end,
                                          @Param("lotIds") List<Long> lotIds);
}
