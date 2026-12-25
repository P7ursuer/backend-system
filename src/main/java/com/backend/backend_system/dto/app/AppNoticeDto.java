package com.backend.backend_system.dto.app;

/**
 * App：站内消息
 */
public record AppNoticeDto(
        Long id,
        String type,
        String title,
        String content,
        String relatedNo,
        boolean read,
        Long createTime) {
}
