package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.ExceptionRecord;
import com.backend.backend_system.entity.WorkOrder;
import com.backend.backend_system.mapper.ExceptionRecordMapper;
import com.backend.backend_system.mapper.WorkOrderMapper;
import com.backend.backend_system.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExceptionService {

    private final ExceptionRecordMapper exceptionRecordMapper;
    private final WorkOrderMapper workOrderMapper;

    // ---- 异常记录 ----
    public PageResult<ExceptionRecord> page(String plateNo, String exceptionType, String handleStatus, PageQuery pageQuery) {
        return PageResult.of(exceptionRecordMapper.count(plateNo, exceptionType, handleStatus),
                exceptionRecordMapper.selectPage(plateNo, exceptionType, handleStatus,
                        pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void report(ExceptionRecord record) {
        if (record.getHandleStatus() == null) {
            record.setHandleStatus("PENDING");
        }
        exceptionRecordMapper.insert(record);
    }

    public void handle(Long id, String handleType, String orderNo) {
        exceptionRecordMapper.handle(id, handleType, SecurityUtils.getUsername(), orderNo);
    }

    // ---- 申诉工单 ----
    public PageResult<WorkOrder> workOrderPage(String type, String status, String title, PageQuery pageQuery) {
        return PageResult.of(workOrderMapper.count(type, status, title),
                workOrderMapper.selectPage(type, status, title, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public void workOrderCreate(WorkOrder order) {
        order.setOrderNo("WO" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        if (order.getApplicant() == null) {
            order.setApplicant(SecurityUtils.getUsername());
        }
        workOrderMapper.insert(order);
    }

    public void workOrderHandle(Long id, String status, String assignee) {
        workOrderMapper.handle(id, status, assignee);
    }
}
