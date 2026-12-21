package com.backend.backend_system.security;

import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.ResultCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户上下文工具
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        throw new BusinessException(ResultCode.UNAUTHORIZED);
    }

    public static Long getUserId() {
        return getLoginUser().getUser().getId();
    }

    public static String getUsername() {
        return getLoginUser().getUser().getUsername();
    }

    public static String getRealName() {
        return getLoginUser().getUser().getRealName();
    }
}
