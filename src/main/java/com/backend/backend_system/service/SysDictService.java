package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.SysDictData;
import com.backend.backend_system.entity.SysDictType;
import com.backend.backend_system.mapper.SysDictDataMapper;
import com.backend.backend_system.mapper.SysDictTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysDictService {

    private final SysDictTypeMapper typeMapper;
    private final SysDictDataMapper dataMapper;

    // ---- 字典类型 ----
    public PageResult<SysDictType> pageType(String dictName, String dictType, PageQuery pageQuery) {
        return PageResult.of(typeMapper.count(dictName, dictType),
                typeMapper.selectPage(dictName, dictType, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void createType(SysDictType type) {
        typeMapper.insert(type);
    }

    public void updateType(SysDictType type) {
        typeMapper.update(type);
    }

    public void deleteType(Long id) {
        typeMapper.deleteById(id);
    }

    // ---- 字典数据 ----
    public PageResult<SysDictData> pageData(String dictType, String dictLabel, PageQuery pageQuery) {
        return PageResult.of(dataMapper.count(dictType, dictLabel),
                dataMapper.selectPage(dictType, dictLabel, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public List<SysDictData> listByType(String dictType) {
        return dataMapper.selectByType(dictType);
    }

    public void createData(SysDictData data) {
        dataMapper.insert(data);
    }

    public void updateData(SysDictData data) {
        dataMapper.update(data);
    }

    public void deleteData(Long id) {
        dataMapper.deleteById(id);
    }
}
