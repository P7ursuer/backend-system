package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.SysRole;
import com.backend.backend_system.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final SysRoleMapper roleMapper;

    public PageResult<SysRole> page(String roleName, Integer status, PageQuery pageQuery) {
        return PageResult.of(roleMapper.count(roleName, status),
                roleMapper.selectPage(roleName, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public List<SysRole> listAll() {
        return roleMapper.selectAll();
    }

    public SysRole getById(Long id) {
        SysRole role = roleMapper.findById(id);
        if (role != null) {
            role.setMenuIds(roleMapper.selectMenuIdsByRoleId(id));
        }
        return role;
    }

    public void create(SysRole role) {
        roleMapper.insert(role);
    }

    public void update(SysRole role) {
        roleMapper.update(role);
    }

    public void delete(Long id) {
        roleMapper.deleteById(id);
    }

    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMapper.deleteRoleMenus(roleId);
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                roleMapper.insertRoleMenu(roleId, menuId);
            }
        }
    }
}
