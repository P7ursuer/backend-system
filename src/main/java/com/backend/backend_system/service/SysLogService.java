package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.SysOperLog;
import com.backend.backend_system.mapper.SysOperLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysLogService {

    private final SysOperLogMapper operLogMapper;

    public PageResult<SysOperLog> page(String operName, String title, PageQuery pageQuery) {
        return PageResult.of(operLogMapper.count(operName, title),
                operLogMapper.selectPage(operName, title, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void delete(Long id) {
        operLogMapper.deleteById(id);
    }
}
