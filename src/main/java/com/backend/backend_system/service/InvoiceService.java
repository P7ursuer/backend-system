package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.AppNotice;
import com.backend.backend_system.entity.InvoiceRequest;
import com.backend.backend_system.mapper.AppNoticeMapper;
import com.backend.backend_system.mapper.InvoiceRequestMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 发票管理：车主在 App 提交开票申请后，由运营在后台开票或驳回。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRequestMapper invoiceRequestMapper;
    private final AppNoticeMapper appNoticeMapper;

    public PageResult<InvoiceRequest> page(String plateNo, String status, PageQuery pageQuery) {
        return PageResult.of(invoiceRequestMapper.count(plateNo, status),
                invoiceRequestMapper.selectPage(plateNo, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public InvoiceRequest detail(Long id) {
        InvoiceRequest request = invoiceRequestMapper.findById(id);
        if (request == null) {
            throw new BusinessException("开票申请不存在");
        }
        return request;
    }

    /** 开票：remark 记录发票号或发票下载地址 */
    @Transactional
    public InvoiceRequest issue(Long id, String remark) {
        return handle(id, "ISSUED", remark);
    }

    /** 驳回：必须填写原因，回显给车主 */
    @Transactional
    public InvoiceRequest reject(Long id, String remark) {
        if (!StringUtils.hasText(remark)) {
            throw new BusinessException("驳回需填写原因");
        }
        return handle(id, "REJECTED", remark.trim());
    }

    private InvoiceRequest handle(Long id, String status, String remark) {
        InvoiceRequest request = invoiceRequestMapper.findById(id);
        if (request == null) {
            throw new BusinessException("开票申请不存在");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException("该申请已处理，请刷新后重试");
        }
        if (invoiceRequestMapper.updateStatus(id, status, remark) == 0) {
            throw new BusinessException("该申请已处理，请刷新后重试");
        }
        notifyApplicant(request, status, remark);
        return invoiceRequestMapper.findById(id);
    }

    /** 开票结果通过站内消息回传给车主，失败不影响开票结果 */
    private void notifyApplicant(InvoiceRequest request, String status, String remark) {
        if (request.getUserId() == null) {
            return;
        }
        try {
            AppNotice notice = new AppNotice();
            notice.setUserId(request.getUserId());
            notice.setNoticeType("INVOICE");
            notice.setRelatedNo(request.getOrderNo());
            if ("ISSUED".equals(status)) {
                notice.setTitle("发票已开具");
                notice.setContent("订单 " + request.getOrderNo() + " 的发票已开具"
                        + (StringUtils.hasText(remark) ? "：" + remark : ""));
            } else {
                notice.setTitle("开票申请未通过");
                notice.setContent("订单 " + request.getOrderNo() + " 的开票申请未通过：" + remark);
            }
            appNoticeMapper.insert(notice);
        } catch (RuntimeException e) {
            log.warn("发票结果通知写入失败 orderNo={}", request.getOrderNo(), e);
        }
    }
}
