package com.backend.backend_system.service;

import com.backend.backend_system.mapper.SyncRevMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 全局配置版本服务。
 *
 * 单机部署下直接在事务内对 sync_rev_counter 做 +1，再读出新值回写到被改记录；
 * 多实例部署时可替换为号段或数据库序列，调用方接口不变。
 */
@Service
@RequiredArgsConstructor
public class SyncRevService {

    private final SyncRevMapper syncRevMapper;

    @Transactional
    public long nextRev() {
        syncRevMapper.increase();
        Long rev = syncRevMapper.currentRev();
        return rev == null ? 0L : rev;
    }

    public long currentRev() {
        Long rev = syncRevMapper.currentRev();
        return rev == null ? 0L : rev;
    }
}
