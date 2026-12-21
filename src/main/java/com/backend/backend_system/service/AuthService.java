package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.ResultCode;
import com.backend.backend_system.dto.LoginRequest;
import com.backend.backend_system.dto.LoginResponse;
import com.backend.backend_system.dto.MenuVO;
import com.backend.backend_system.entity.SysMenu;
import com.backend.backend_system.entity.SysUser;
import com.backend.backend_system.mapper.SysMenuMapper;
import com.backend.backend_system.security.JwtUtil;
import com.backend.backend_system.security.LoginUser;
import com.backend.backend_system.security.SecurityUtils;
import com.backend.backend_system.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtUtil jwtUtil;
    private final SysMenuMapper menuMapper;
    private final SysMenuService menuService;

    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            if (!authentication.isAuthenticated()) {
                throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
            }
        } catch (AuthenticationException e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }
        LoginUser loginUser = (LoginUser) userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtUtil.generateToken(loginUser.getUser().getId(), loginUser.getUsername());
        return new LoginResponse(token, loginUser.getUsername(),
                loginUser.getUser().getRealName(), loginUser.getRoles(), loginUser.getPermissions());
    }

    /**
     * 获取当前登录用户信息、权限与菜单路由
     */
    public Map<String, Object> getInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();

        List<SysMenu> menus;
        if (loginUser.getRoles().contains(UserDetailsServiceImpl.SUPER_ADMIN_ROLE)) {
            menus = menuMapper.selectAll();
        } else {
            menus = menuMapper.selectMenusByUserId(user.getId());
        }
        // 仅返回目录与菜单，用于前端路由
        List<SysMenu> routers = menus.stream()
                .filter(m -> !"F".equals(m.getMenuType()))
                .toList();
        List<MenuVO> menuTree = menuService.buildTree(routers);

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("roles", loginUser.getRoles());
        result.put("permissions", loginUser.getPermissions());
        result.put("menus", menuTree);
        return result;
    }
}
