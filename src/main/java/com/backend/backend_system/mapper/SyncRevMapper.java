package com.backend.backend_system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 全局配置版本计数器：任何配置写入都在同一事务内 +1 并回写到被改记录
 */
@Mapper
public interface SyncRevMapper {

    @Update("UPDATE sync_rev_counter SET current_rev = current_rev + 1 WHERE id = 1")
    int increase();

    @Select("SELECT current_rev FROM sync_rev_counter WHERE id = 1")
    Long currentRev();
}
