package com.backend.backend_system.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实体基类
 */
@Data
public abstract class BaseEntity {

    private Long id;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
