package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.AppUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AppUserMapper {

    @Select("SELECT * FROM app_user WHERE phone = #{phone}")
    AppUser findByPhone(String phone);

    @Select("SELECT * FROM app_user WHERE username = #{username}")
    AppUser findByUsername(String username);

    @Select("SELECT * FROM app_user WHERE id = #{id}")
    AppUser findById(Long id);

    @Select("<script>" +
            "SELECT u.*, " +
            "(SELECT COUNT(*) FROM space_reservation r WHERE r.user_id = u.id) AS reservationCount, " +
            "(SELECT COUNT(*) FROM space_reservation r WHERE r.user_id = u.id AND r.status = 'ACTIVE') AS activeReservationCount " +
            "FROM app_user u WHERE 1 = 1" +
            "<if test='username != null and username != \"\"'> AND u.username LIKE CONCAT('%', #{username}, '%')</if>" +
            "<if test='phone != null and phone != \"\"'> AND u.phone LIKE CONCAT('%', #{phone}, '%')</if>" +
            "<if test='status != null'> AND u.status = #{status}</if>" +
            " ORDER BY u.id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<AppUser> selectPage(@Param("username") String username, @Param("phone") String phone,
                             @Param("status") Integer status,
                             @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM app_user WHERE 1 = 1" +
            "<if test='username != null and username != \"\"'> AND username LIKE CONCAT('%', #{username}, '%')</if>" +
            "<if test='phone != null and phone != \"\"'> AND phone LIKE CONCAT('%', #{phone}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("username") String username, @Param("phone") String phone,
               @Param("status") Integer status);

    @Insert("INSERT INTO app_user (username, password, phone, nickname, login_method, status, last_login_time) " +
            "VALUES (#{username}, #{password}, #{phone}, #{nickname}, #{loginMethod}, #{status}, #{lastLoginTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AppUser user);

    @Update("UPDATE app_user SET nickname = #{nickname}, login_method = #{loginMethod} WHERE id = #{id}")
    int update(AppUser user);

    @Update("UPDATE app_user SET last_login_time = NOW() WHERE id = #{id}")
    int touchLogin(Long id);

    @Update("UPDATE app_user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
