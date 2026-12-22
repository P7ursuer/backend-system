package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.ParkingLot;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ParkingLotMapper {

    @Select("<script>" +
            "SELECT * FROM parking_lot WHERE 1 = 1" +
            "<if test='lotName != null and lotName != \"\"'> AND lot_name LIKE CONCAT('%', #{lotName}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<ParkingLot> selectPage(@Param("lotName") String lotName, @Param("status") Integer status,
                                @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM parking_lot WHERE 1 = 1" +
            "<if test='lotName != null and lotName != \"\"'> AND lot_name LIKE CONCAT('%', #{lotName}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("lotName") String lotName, @Param("status") Integer status);

    @Select("SELECT * FROM parking_lot WHERE id = #{id}")
    ParkingLot findById(Long id);

    @Select("SELECT * FROM parking_lot ORDER BY id")
    List<ParkingLot> selectAll();

    /** 按车场编码查询（移动端对外使用 lot_code） */
    @Select("SELECT * FROM parking_lot WHERE lot_code = #{lotCode}")
    ParkingLot findByCode(String lotCode);

    /** 移动端可见车场：已配置编码且运营中 */
    @Select("SELECT * FROM parking_lot WHERE lot_code IS NOT NULL AND status = 0 ORDER BY id")
    List<ParkingLot> selectAppLots();

    @Insert("INSERT INTO parking_lot (lot_code, lot_name, address, longitude, latitude, business_hours, total_spaces, " +
            "contact_phone, image_url, status, remark) VALUES (#{lotCode}, #{lotName}, #{address}, #{longitude}, #{latitude}, " +
            "#{businessHours}, #{totalSpaces}, #{contactPhone}, #{imageUrl}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParkingLot lot);

    @Update("UPDATE parking_lot SET lot_code = #{lotCode}, lot_name = #{lotName}, address = #{address}, " +
            "longitude = #{longitude}, latitude = #{latitude}, business_hours = #{businessHours}, total_spaces = #{totalSpaces}, " +
            "contact_phone = #{contactPhone}, image_url = #{imageUrl}, status = #{status}, remark = #{remark} WHERE id = #{id}")
    int update(ParkingLot lot);

    @Delete("DELETE FROM parking_lot WHERE id = #{id}")
    int deleteById(Long id);
}
