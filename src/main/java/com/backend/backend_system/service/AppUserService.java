package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.AppUser;
import com.backend.backend_system.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 管理端车主账号：只做查询与启停，注册由 App 自助完成。
 */
@Service
@RequiredArgsConstructor
public class AppUserService {

    private final AppUserMapper appUserMapper;

    public PageResult<AppUser> page(String username, String phone, Integer status, PageQuery pageQuery) {
        return PageResult.of(appUserMapper.count(username, phone, status),
                appUserMapper.selectPage(username, phone, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void updateStatus(Long id, Integer status) {
        AppUser user = appUserMapper.findById(id);
        if (user == null) {
            throw new BusinessException("车主不存在");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法");
        }
        appUserMapper.updateStatus(id, status);
    }
}
