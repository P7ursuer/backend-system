package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SysRole;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysRoleMapper {

    @Select("<script>" +
            "SELECT * FROM sys_role WHERE deleted = 0" +
            "<if test='roleName != null and roleName != \"\"'> AND role_name LIKE CONCAT('%', #{roleName}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY sort ASC, id DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<SysRole> selectPage(@Param("roleName") String roleName, @Param("status") Integer status,
                             @Param("offset") int offset, @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_role WHERE deleted = 0" +
            "<if test='roleName != null and roleName != \"\"'> AND role_name LIKE CONCAT('%', #{roleName}, '%')</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "</script>")
    long count(@Param("roleName") String roleName, @Param("status") Integer status);

    @Select("SELECT * FROM sys_role WHERE id = #{id} AND deleted = 0")
    SysRole findById(Long id);

    @Select("SELECT * FROM sys_role WHERE deleted = 0 ORDER BY sort ASC")
    List<SysRole> selectAll();

    @Select("SELECT r.* FROM sys_role r JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.deleted = 0")
    List<SysRole> selectByUserId(Long userId);

    @Select("SELECT role_key FROM sys_role r JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.deleted = 0")
    List<String> selectRoleKeysByUserId(Long userId);

    @Insert("INSERT INTO sys_role (role_name, role_key, sort, status, data_scope, remark) " +
            "VALUES (#{roleName}, #{roleKey}, #{sort}, #{status}, #{dataScope}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysRole role);

    @Update("UPDATE sys_role SET role_name = #{roleName}, role_key = #{roleKey}, sort = #{sort}, " +
            "status = #{status}, data_scope = #{dataScope}, remark = #{remark} WHERE id = #{id}")
    int update(SysRole role);

    @Update("UPDATE sys_role SET deleted = 1 WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId}")
    List<Long> selectMenuIdsByRoleId(Long roleId);

    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    int deleteRoleMenus(Long roleId);

    @Insert("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (#{roleId}, #{menuId})")
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
