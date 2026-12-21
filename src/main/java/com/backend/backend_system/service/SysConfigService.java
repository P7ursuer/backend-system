package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.SysConfig;
import com.backend.backend_system.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysConfigService {

    private final SysConfigMapper configMapper;

    public PageResult<SysConfig> page(String configName, PageQuery pageQuery) {
        return PageResult.of(configMapper.count(configName),
                configMapper.selectPage(configName, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public String getValue(String key) {
        SysConfig config = configMapper.findByKey(key);
        return config == null ? null : config.getConfigValue();
    }

    public void create(SysConfig config) {
        configMapper.insert(config);
    }

    public void update(SysConfig config) {
        configMapper.update(config);
    }

    public void delete(Long id) {
        configMapper.deleteById(id);
    }
}
