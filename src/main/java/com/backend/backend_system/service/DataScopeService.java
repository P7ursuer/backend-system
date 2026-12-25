package com.backend.backend_system.service;

import com.backend.backend_system.mapper.SysUserMapper;
import com.backend.backend_system.security.LoginUser;
import com.backend.backend_system.security.SecurityUtils;
import com.backend.backend_system.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车场数据权限：超级管理员或未绑定车场的账号保持全量可见，
 * 其余账号仅能访问被授权的停车场数据。
 */
@Service
@RequiredArgsConstructor
public class DataScopeService {

    private final SysUserMapper userMapper;

    /** 返回 null 表示不限制；返回列表表示仅可见这些车场 */
    public List<Long> lotIds() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        List<String> roles = loginUser.getRoles();
        if (roles != null && roles.contains(UserDetailsServiceImpl.SUPER_ADMIN_ROLE)) {
            return null;
        }
        List<Long> lotIds = userMapper.selectLotIdsByUserId(loginUser.getUser().getId());
        return (lotIds == null || lotIds.isEmpty()) ? null : lotIds;
    }
}
