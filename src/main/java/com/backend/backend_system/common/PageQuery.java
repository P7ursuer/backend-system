package com.backend.backend_system.common;

import lombok.Data;

/**
 * 分页查询基础参数
 */
@Data
public class PageQuery {

    private Integer pageNum = 1;
    private Integer pageSize = 10;

    public int getOffset() {
        int num = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        return (num - 1) * size;
    }

    public int getLimit() {
        return (pageSize == null || pageSize < 1) ? 10 : pageSize;
    }
}
