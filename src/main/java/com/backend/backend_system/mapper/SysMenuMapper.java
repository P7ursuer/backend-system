package com.backend.backend_system.mapper;

import com.backend.backend_system.entity.SysMenu;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysMenuMapper {

    @Select("SELECT * FROM sys_menu ORDER BY parent_id ASC, sort ASC")
    List<SysMenu> selectAll();

    @Select("SELECT * FROM sys_menu WHERE id = #{id}")
    SysMenu findById(Long id);

    @Select("SELECT DISTINCT m.perms FROM sys_menu m JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "JOIN sys_user_role ur ON ur.role_id = rm.role_id " +
            "WHERE ur.user_id = #{userId} AND m.perms IS NOT NULL AND m.perms != '' AND m.status = 0")
    List<String> selectPermsByUserId(Long userId);

    @Select("SELECT DISTINCT perms FROM sys_menu WHERE perms IS NOT NULL AND perms != '' AND status = 0")
    List<String> selectAllPerms();

    @Select("SELECT DISTINCT m.* FROM sys_menu m JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "JOIN sys_user_role ur ON ur.role_id = rm.role_id " +
            "WHERE ur.user_id = #{userId} AND m.status = 0 ORDER BY m.parent_id ASC, m.sort ASC")
    List<SysMenu> selectMenusByUserId(Long userId);

    @Insert("INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status) " +
            "VALUES (#{parentId}, #{menuName}, #{menuType}, #{path}, #{component}, #{perms}, #{icon}, #{sort}, #{visible}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysMenu menu);

    @Update("UPDATE sys_menu SET parent_id = #{parentId}, menu_name = #{menuName}, menu_type = #{menuType}, " +
            "path = #{path}, component = #{component}, perms = #{perms}, icon = #{icon}, sort = #{sort}, " +
            "visible = #{visible}, status = #{status} WHERE id = #{id}")
    int update(SysMenu menu);

    @Delete("DELETE FROM sys_menu WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT COUNT(*) FROM sys_menu WHERE parent_id = #{id}")
    long countChildren(Long id);
}
