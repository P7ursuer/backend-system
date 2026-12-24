package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.Beacon;
import com.backend.backend_system.mapper.BeaconMapper;
import com.backend.backend_system.mapper.ParkingAreaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 信标台账：楼层内 iBeacon 的 UUID/Major/Minor 与安装坐标维护。
 */
@Service
@RequiredArgsConstructor
public class BeaconService {

    private final BeaconMapper beaconMapper;
    private final ParkingAreaMapper areaMapper;
    private final SyncRevService syncRevService;

    public PageResult<Beacon> page(Long lotId, Long areaId, String status, String keyword, PageQuery pageQuery) {
        return PageResult.of(beaconMapper.count(lotId, areaId, status, keyword),
                beaconMapper.selectPage(lotId, areaId, status, keyword, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    public List<Beacon> listByArea(Long areaId) {
        return beaconMapper.selectByAreaId(areaId);
    }

    @Transactional
    public void create(Beacon beacon) {
        requireArea(beacon.getAreaId());
        normalize(beacon);
        long rev = syncRevService.nextRev();
        beacon.setRev(rev);
        Beacon existing = beaconMapper.findByKey(beacon.getUuid(), beacon.getMajor(), beacon.getMinor());
        if (existing != null) {
            if (existing.getDeleted() != null && existing.getDeleted() == 1) {
                beacon.setId(existing.getId());
                beaconMapper.restore(beacon);
                return;
            }
            throw new BusinessException("信标 " + beacon.getUuid() + "/" + beacon.getMajor() + "/" + beacon.getMinor()
                    + " 已存在");
        }
        beaconMapper.insert(beacon);
    }

    @Transactional
    public void update(Beacon beacon) {
        requireArea(beacon.getAreaId());
        normalize(beacon);
        Beacon current = beaconMapper.findById(beacon.getId());
        if (current == null) {
            throw new BusinessException("信标不存在");
        }
        Beacon sameKey = beaconMapper.findByKey(beacon.getUuid(), beacon.getMajor(), beacon.getMinor());
        if (sameKey != null && !sameKey.getId().equals(beacon.getId())) {
            throw new BusinessException("信标 UUID/Major/Minor 与其他记录冲突");
        }
        beacon.setRev(syncRevService.nextRev());
        beaconMapper.update(beacon);
    }

    @Transactional
    public void delete(Long id) {
        Beacon beacon = beaconMapper.findById(id);
        if (beacon == null) {
            throw new BusinessException("信标不存在");
        }
        beaconMapper.softDelete(id, syncRevService.nextRev());
    }

    /**
     * CSV 批量导入：每行 uuid,major,minor,x,y[,txPower,installHeight,battery,status]
     * 支持首行表头，返回逐行错误。
     */
    @Transactional
    public Map<String, Object> importCsv(Long areaId, String csv) {
        requireArea(areaId);
        List<Map<String, Object>> errors = new ArrayList<>();
        int success = 0;
        String[] lines = csv == null ? new String[0] : csv.split("\\r?\\n");
        long rev = syncRevService.nextRev();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] cells = line.split(",", -1);
            for (int c = 0; c < cells.length; c++) {
                cells[c] = cells[c].trim();
            }
            if (cells[0].equalsIgnoreCase("uuid")) {
                continue;
            }
            try {
                if (cells.length < 5) {
                    throw new IllegalArgumentException("至少需要 uuid,major,minor,x,y");
                }
                Beacon beacon = new Beacon();
                beacon.setAreaId(areaId);
                beacon.setUuid(cells[0]);
                beacon.setMajor(Integer.parseInt(cells[1]));
                beacon.setMinor(Integer.parseInt(cells[2]));
                beacon.setX(new BigDecimal(cells[3]));
                beacon.setY(new BigDecimal(cells[4]));
                beacon.setTxPower(cells.length > 5 && !cells[5].isEmpty() ? Integer.parseInt(cells[5]) : -59);
                beacon.setInstallHeight(cells.length > 6 && !cells[6].isEmpty() ? new BigDecimal(cells[6]) : null);
                beacon.setBattery(cells.length > 7 && !cells[7].isEmpty() ? Integer.parseInt(cells[7]) : null);
                beacon.setStatus(cells.length > 8 && !cells[8].isEmpty() ? cells[8] : "ACTIVE");
                beacon.setRev(rev);
                normalize(beacon);
                Beacon existing = beaconMapper.findByKey(beacon.getUuid(), beacon.getMajor(), beacon.getMinor());
                if (existing != null) {
                    if (existing.getDeleted() != null && existing.getDeleted() == 1) {
                        beacon.setId(existing.getId());
                        beaconMapper.restore(beacon);
                    } else if (!existing.getAreaId().equals(areaId)) {
                        throw new IllegalArgumentException("该信标已登记在其他楼层？");
                    } else {
                        beacon.setId(existing.getId());
                        beaconMapper.update(beacon);
                    }
                } else {
                    beaconMapper.insert(beacon);
                }
                success++;
            } catch (Exception e) {
                Map<String, Object> error = new LinkedHashMap<>();
                error.put("line", i + 1);
                error.put("content", line);
                error.put("reason", e.getMessage());
                errors.add(error);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", success);
        result.put("errors", errors);
        return result;
    }

    private void requireArea(Long areaId) {
        if (areaId == null || areaMapper.findById(areaId) == null) {
            throw new BusinessException("楼层不存在或已删除");
        }
    }

    private void normalize(Beacon beacon) {
        if (!StringUtils.hasText(beacon.getUuid())) {
            throw new BusinessException("请填写信标 UUID");
        }
        if (beacon.getMajor() == null || beacon.getMinor() == null) {
            throw new BusinessException("请填写信标 Major / Minor");
        }
        if (beacon.getX() == null || beacon.getY() == null) {
            throw new BusinessException("请填写信标安装坐标");
        }
        beacon.setUuid(beacon.getUuid().trim().toUpperCase());
        if (!StringUtils.hasText(beacon.getStatus())) {
            beacon.setStatus("ACTIVE");
        }
        if (beacon.getTxPower() == null) {
            beacon.setTxPower(-59);
        }
    }
}
