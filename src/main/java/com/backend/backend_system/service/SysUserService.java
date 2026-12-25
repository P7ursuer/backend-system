package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.SysRole;
import com.backend.backend_system.entity.SysUser;
import com.backend.backend_system.mapper.SysUserMapper;
import com.backend.backend_system.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<SysUser> page(String username, Integer status, PageQuery pageQuery) {
        List<SysUser> list = userMapper.selectPage(username, status, pageQuery.getOffset(), pageQuery.getLimit());
        long total = userMapper.count(username, status);
        return PageResult.of(total, list);
    }

    public SysUser getById(Long id) {
        SysUser user = userMapper.findById(id);
        if (user != null) {
            user.setRoleIds(userMapper.selectRoleIdsByUserId(id));
            List<SysRole> roles = userMapper.selectRolesByUserId(id);
            user.setRoleNames(roles.stream().map(SysRole::getRoleName).toList());
        }
        return user;
    }

    public void create(SysUser user) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new BusinessException("账号已存在");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            // 初始密码由管理员首次登录后立即修改，不再使用弱口令
            user.setPassword("Parking@2026");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateBy(SecurityUtils.getUsername());
        if (user.getStatus() == null) {
            user.setStatus(0);
        }
        userMapper.insert(user);
        if (user.getRoleIds() != null) {
            saveRoles(user.getId(), user.getRoleIds());
        }
    }

    public void update(SysUser user) {
        userMapper.update(user);
        if (user.getRoleIds() != null) {
            saveRoles(user.getId(), user.getRoleIds());
        }
    }

    public void delete(Long id) {
        if (id != null && id == 1L) {
            throw new BusinessException("内置超级管理员不可删除");
        }
        userMapper.deleteById(id);
        userMapper.deleteUserRoles(id);
        userMapper.deleteUserLots(id);
    }

    public void resetPassword(Long id, String password) {
        userMapper.resetPassword(id, passwordEncoder.encode(password));
    }

    public void changeStatus(Long id, Integer status) {
        if (id != null && id == 1L) {
            throw new BusinessException("内置超级管理员不可停用");
        }
        userMapper.updateStatus(id, status);
    }

    @Transactional
    public void saveRoles(Long userId, List<Long> roleIds) {
        userMapper.deleteUserRoles(userId);
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                userMapper.insertUserRole(userId, roleId);
            }
        }
    }

    public List<Long> lotIds(Long userId) {
        return userMapper.selectLotIdsByUserId(userId);
    }

    @Transactional
    public void saveLots(Long userId, List<Long> lotIds) {
        userMapper.deleteUserLots(userId);
        if (lotIds != null) {
            for (Long lotId : lotIds) {
                userMapper.insertUserLot(userId, lotId);
            }
        }
    }
}
