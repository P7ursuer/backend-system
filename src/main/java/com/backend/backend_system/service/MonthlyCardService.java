package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.MonthlyCard;
import com.backend.backend_system.mapper.MonthlyCardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MonthlyCardService {

    private final MonthlyCardMapper monthlyCardMapper;

    public PageResult<MonthlyCard> page(String plateNo, String status, PageQuery pageQuery) {
        return PageResult.of(monthlyCardMapper.count(plateNo, status),
                monthlyCardMapper.selectPage(plateNo, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public MonthlyCard getById(Long id) {
        return monthlyCardMapper.findById(id);
    }

    public void create(MonthlyCard card) {
        monthlyCardMapper.insert(card);
    }

    public void update(MonthlyCard card) {
        monthlyCardMapper.update(card);
    }

    public void delete(Long id) {
        monthlyCardMapper.deleteById(id);
    }
}
