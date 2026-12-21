package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.FeeRule;
import com.backend.backend_system.entity.FeeRuleTemplate;
import com.backend.backend_system.mapper.FeeRuleMapper;
import com.backend.backend_system.mapper.FeeRuleTemplateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeeRuleService {

    private final FeeRuleMapper feeRuleMapper;
    private final FeeRuleTemplateMapper templateMapper;

    public PageResult<FeeRule> page(Long lotId, String vehicleCategory, PageQuery pageQuery) {
        return PageResult.of(feeRuleMapper.count(lotId, vehicleCategory),
                feeRuleMapper.selectPage(lotId, vehicleCategory, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public FeeRule getById(Long id) {
        return feeRuleMapper.findById(id);
    }

    public void create(FeeRule rule) {
        feeRuleMapper.insert(rule);
    }

    public void update(FeeRule rule) {
        feeRuleMapper.update(rule);
    }

    public void delete(Long id) {
        feeRuleMapper.deleteById(id);
    }

    // ---- 收费模板 ----
    public PageResult<FeeRuleTemplate> templatePage(String templateName, PageQuery pageQuery) {
        return PageResult.of(templateMapper.count(templateName),
                templateMapper.selectPage(templateName, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void createTemplate(FeeRuleTemplate template) {
        templateMapper.insert(template);
    }

    public void updateTemplate(FeeRuleTemplate template) {
        templateMapper.update(template);
    }

    public void deleteTemplate(Long id) {
        templateMapper.deleteById(id);
    }
}
