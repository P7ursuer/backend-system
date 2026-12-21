package com.backend.backend_system.security;

import com.backend.backend_system.entity.SysUser;
import com.backend.backend_system.mapper.SysMenuMapper;
import com.backend.backend_system.mapper.SysRoleMapper;
import com.backend.backend_system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 根据用户名加载登录用户与权限
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    public static final String SUPER_ADMIN_ROLE = "admin";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("账号或密码错误");
        }
        List<String> roleKeys = roleMapper.selectRoleKeysByUserId(user.getId());
        List<String> permissions;
        if (roleKeys.contains(SUPER_ADMIN_ROLE)) {
            // 超级管理员拥有全部权限
            permissions = menuMapper.selectAllPerms();
        } else {
            permissions = menuMapper.selectPermsByUserId(user.getId());
        }
        return new LoginUser(user, permissions, roleKeys);
    }
}
