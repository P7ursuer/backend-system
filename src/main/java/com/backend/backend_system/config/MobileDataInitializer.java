package com.backend.backend_system.config;

import com.backend.backend_system.entity.ParkingArea;
import com.backend.backend_system.entity.ParkingLot;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.mapper.ParkingAreaMapper;
import com.backend.backend_system.mapper.ParkingLotMapper;
import com.backend.backend_system.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 移动端演示车场初始化。
 *
 * Android App 的室内地图（车道、路网、车位坐标）内置在客户端，车位主键形如
 * gaoke_B1_A01，因此后端需要提供与之对应的车场编码、楼层编码和车位编号。
 * 这里按「不存在才创建」的方式补齐两个车场，便于 App 直接联调真实接口。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MobileDataInitializer implements ApplicationRunner {

    private static final String[] ROW_NAMES = {"A", "B", "C", "D"};
    private static final float[] ROW_Y = {3f, 16f, 29f, 42f};

    private record LotSeed(String code, String name, String address, double longitude, double latitude,
                           String businessHours, List<String> floors, int spotsPerRow) {
    }

    private static final List<LotSeed> SEEDS = List.of(
            new LotSeed("gaoke", "高科大厦地上停车场",
                    "武汉市洪山区佳园路 2 号（珞喻东路与佳园路交叉口）",
                    114.4274, 30.5085, "24 小时开放", List.of("B1", "B2"), 15),
            new LotSeed("huigu", "武汉慧谷时空-门前停车场",
                    "武汉市洪山区珞喻东路 4 号（珞喻东路与佳园路交叉口）",
                    114.4288, 30.5078, "24 小时开放", List.of("B1", "B2", "B3"), 10)
    );

    private final ParkingLotMapper lotMapper;
    private final ParkingAreaMapper areaMapper;
    private final ParkingSpaceMapper spaceMapper;

    @Override
    public void run(ApplicationArguments args) {
        for (LotSeed seed : SEEDS) {
            try {
                ensureLot(seed);
            } catch (Exception e) {
                log.warn("移动端演示车场 {} 初始化失败（请确认已执行最新 schema.sql）：{}", seed.code(), e.getMessage());
            }
        }
    }

    private void ensureLot(LotSeed seed) {
        ParkingLot lot = lotMapper.findByCode(seed.code());
        if (lot == null) {
            lot = new ParkingLot();
            lot.setLotCode(seed.code());
            lot.setLotName(seed.name());
            lot.setAddress(seed.address());
            lot.setLongitude(BigDecimal.valueOf(seed.longitude()));
            lot.setLatitude(BigDecimal.valueOf(seed.latitude()));
            lot.setBusinessHours(seed.businessHours());
            lot.setTotalSpaces(seed.floors().size() * seed.spotsPerRow() * ROW_NAMES.length);
            lot.setStatus(0);
            lot.setRemark("移动端室内导航演示车场");
            lotMapper.insert(lot);
            log.info("已创建移动端演示车场 {}({})", seed.name(), seed.code());
        }

        final Long lotId = lot.getId();
        List<ParkingArea> existingAreas = areaMapper.selectByLotId(lotId);
        boolean createdSpaces = false;
        for (int floorIndex = 0; floorIndex < seed.floors().size(); floorIndex++) {
            String floor = seed.floors().get(floorIndex);
            int sort = floorIndex + 1;
            ParkingArea area = existingAreas.stream()
                    .filter(a -> floor.equals(a.getAreaCode()))
                    .findFirst()
                    .orElseGet(() -> createArea(lotId, floor, sort));
            if (spaceMapper.countByArea(area.getId()) == 0) {
                createSpaces(lotId, area, seed.spotsPerRow(), floorIndex);
                createdSpaces = true;
            }
        }

        if (createdSpaces) {
            lot.setTotalSpaces((int) spaceMapper.countByLot(lotId));
            lotMapper.update(lot);
            log.info("已创建演示车位 {} 个（车场 {}）", lot.getTotalSpaces(), seed.code());
        }
    }

    private ParkingArea createArea(Long lotId, String floor, int sort) {
        ParkingArea area = new ParkingArea();
        area.setLotId(lotId);
        area.setAreaName(floor + " 层");
        area.setAreaCode(floor);
        area.setFloorNo(floor);
        area.setSort(sort);
        area.setRemark("室内导航楼层");
        areaMapper.insert(area);
        return area;
    }

    private void createSpaces(Long lotId, ParkingArea area, int spotsPerRow, int floorIndex) {
        for (int row = 0; row < ROW_NAMES.length; row++) {
            for (int index = 0; index < spotsPerRow; index++) {
                ParkingSpace space = new ParkingSpace();
                space.setLotId(lotId);
                space.setAreaId(area.getId());
                space.setSpaceNo(ROW_NAMES[row] + String.format("%02d", index + 1));
                space.setSpaceType((index + row * 3 + floorIndex) % 7 == 0 ? "CHARGING" : "STANDARD");
                // 与室内地图一致的坐标，方便后台平面图与 App 车位位置对应
                space.setXCoordinate(BigDecimal.valueOf(14d + index * 5d));
                space.setYCoordinate(BigDecimal.valueOf(ROW_Y[row]));
                space.setStatus((index * 7 + row * 11 + floorIndex * 3) % 10 < 4 ? "OCCUPIED" : "FREE");
                space.setRemark("演示车位");
                spaceMapper.insert(space);
            }
        }
    }
}
