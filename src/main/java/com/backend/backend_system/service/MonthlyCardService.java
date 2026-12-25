package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.MonthlyCard;
import com.backend.backend_system.mapper.MonthlyCardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class MonthlyCardService {

    private final MonthlyCardMapper monthlyCardMapper;

    /**
     * 判断车牌在当前车场是否处于月卡有效期内。
     * lot_ids 为空表示全场通用，多个车场以英文逗号分隔。
     */
    public boolean covers(String plateNo, Long lotId) {
        if (!StringUtils.hasText(plateNo) || lotId == null) {
            return false;
        }
        MonthlyCard card = monthlyCardMapper.findActiveByPlate(plateNo.trim().toUpperCase());
        if (card == null) {
            return false;
        }
        if (!StringUtils.hasText(card.getLotIds())) {
            return true;
        }
        String target = String.valueOf(lotId);
        return Arrays.stream(card.getLotIds().split(","))
                .map(String::trim)
                .anyMatch(target::equals);
    }

    public PageResult<MonthlyCard> page(String plateNo, String status, PageQuery pageQuery) {
        return PageResult.of(monthlyCardMapper.count(plateNo, status),
                monthlyCardMapper.selectPage(plateNo, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public MonthlyCard getById(Long id) {
        return monthlyCardMapper.findById(id);
    }

    public void create(MonthlyCard card) {
        if (card.getAutoRenew() == null) {
            card.setAutoRenew(0);
        }
        monthlyCardMapper.insert(card);
    }

    public void update(MonthlyCard card) {
        if (card.getAutoRenew() == null) {
            card.setAutoRenew(0);
        }
        monthlyCardMapper.update(card);
    }

    public void delete(Long id) {
        monthlyCardMapper.deleteById(id);
    }

    /** 开启/关闭自动续费 */
    public void updateAutoRenew(Long id, boolean enabled) {
        monthlyCardMapper.updateAutoRenew(id, enabled ? 1 : 0);
    }
}
