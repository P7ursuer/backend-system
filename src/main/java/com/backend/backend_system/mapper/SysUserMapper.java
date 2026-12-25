package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SysRole;
import com.backend.backend_system.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysUserMapper {

    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser findByUsername(String username);

    @Select("SELECT * FROM sys_user WHERE id = #{id} AND deleted = 0")
    SysUser findById(Long id);

    @Select("<script>" +
            "SELECT * FROM sys_user WHERE deleted = 0" +
            "<if test='username != null and username != \"\"'> AND username LIKE CONCAT('%', #{username}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<SysUser> selectPage(@Param("username") String username, @Param("status") Integer status,
                             @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_user WHERE deleted = 0" +
            "<if test='username != null and username != \"\"'> AND username LIKE CONCAT('%', #{username}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("username") String username, @Param("status") Integer status);

    @Insert("INSERT INTO sys_user (username, password, real_name, phone, email, avatar, status, remark, create_by) " +
            "VALUES (#{username}, #{password}, #{realName}, #{phone}, #{email}, #{avatar}, #{status}, #{remark}, #{createBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Update("UPDATE sys_user SET real_name = #{realName}, phone = #{phone}, email = #{email}, " +
            "avatar = #{avatar}, status = #{status}, remark = #{remark} WHERE id = #{id}")
    int update(SysUser user);

    @Update("UPDATE sys_user SET deleted = 1 WHERE id = #{id}")
    int deleteById(Long id);

    @Update("UPDATE sys_user SET password = #{password} WHERE id = #{id}")
    int resetPassword(@Param("id") Long id, @Param("password") String password);

    @Update("UPDATE sys_user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Select("SELECT r.* FROM sys_role r JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.deleted = 0")
    List<SysRole> selectRolesByUserId(Long userId);

    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(Long userId);

    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int deleteUserRoles(Long userId);

    @Insert("INSERT INTO sys_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    @Select("SELECT lot_id FROM sys_user_lot WHERE user_id = #{userId}")
    List<Long> selectLotIdsByUserId(Long userId);

    @Delete("DELETE FROM sys_user_lot WHERE user_id = #{userId}")
    int deleteUserLots(Long userId);

    @Insert("INSERT INTO sys_user_lot (user_id, lot_id) VALUES (#{userId}, #{lotId})")
    int insertUserLot(@Param("userId") Long userId, @Param("lotId") Long lotId);
}
