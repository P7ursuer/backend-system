package com.backend.backend_system.service;

import com.backend.backend_system.dto.app.AppBootstrapResponse;
import com.backend.backend_system.dto.app.AppStatusResponse;
import com.backend.backend_system.entity.*;
import com.backend.backend_system.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 移动端配置包与状态包装配。
 *
 * 配置包只在全局版本变化时下发完整内容；状态包只含车位状态，供 5 秒轮询与 ETag/304 使用。
 */
@Service
@RequiredArgsConstructor
public class AppConfigService {

    private final ParkingLotMapper lotMapper;
    private final ParkingAreaMapper areaMapper;
    private final ParkingSpaceMapper spaceMapper;
    private final IndoorNodeMapper nodeMapper;
    private final IndoorEdgeMapper edgeMapper;
    private final IndoorLandmarkMapper landmarkMapper;
    private final BeaconMapper beaconMapper;
    private final SpaceReservationMapper reservationMapper;
    private final SyncRevService syncRevService;

    /** 预约保留时长（分钟），与后台定时释放任务共用同一配置 */
    @Value("${app.reservation.hold-minutes:30}")
    private int reservationHoldMinutes;

    // ---------------------------------------------------------------- 配置包

    public AppBootstrapResponse bootstrap(Long clientRev) {
        long rev = syncRevService.currentRev();
        AppBootstrapResponse response = new AppBootstrapResponse();
        response.setRev(rev);
        response.setServerTime(System.currentTimeMillis());
        response.setReservationHoldMinutes(reservationHoldMinutes);
        if (clientRev != null && clientRev == rev) {
            response.setFull(false);
            return response;
        }
        response.setFull(true);
        List<ParkingLot> lots = lotMapper.selectConfigLots();

        List<AppBootstrapResponse.Lot> lotDtos = new ArrayList<>();
        for (ParkingLot lot : lots) {
            if (lot.getStatus() != null && lot.getStatus() != 0) {
                continue;
            }
            lotDtos.add(toLotDto(lot));
        }
        response.setLots(lotDtos);

        AppBootstrapResponse.Removed removed = response.getRemoved();
        removed.setLotIds(lotMapper.selectDeletedCodes());
        List<String> areaIds = new ArrayList<>();
        for (ParkingLot lot : lots) {
            areaIds.addAll(areaMapper.selectDeletedCodes(lot.getId()));
        }
        removed.setAreaIds(areaIds);
        removed.setSpaceIds(spaceMapper.selectDeletedSpotIds());
        removed.setBeaconKeys(beaconMapper.selectDeletedKeys());
        return response;
    }

    private AppBootstrapResponse.Lot toLotDto(ParkingLot lot) {
        String lotCode = lot.getLotCode();
        List<ParkingArea> areas = areaMapper.selectByLotId(lot.getId());

        AppBootstrapResponse.Lot dto = new AppBootstrapResponse.Lot();
        dto.setId(lotCode);
        dto.setName(lot.getLotName());
        dto.setAddress(lot.getAddress());
        dto.setOpenHours(lot.getBusinessHours());
        dto.setPriceDescription(lot.getPriceDescription());
        dto.setTags(splitTags(lot.getTags()));
        dto.setLatitude(lot.getLatitude() == null ? null : lot.getLatitude().doubleValue());
        dto.setLongitude(lot.getLongitude() == null ? null : lot.getLongitude().doubleValue());
        dto.setEntranceName(lot.getEntranceName());
        dto.setGeoFenceMeters(lot.getGeoFenceMeters() == null ? 50 : lot.getGeoFenceMeters());
        dto.setNavEnabled(lot.getNavEnabled() != null && lot.getNavEnabled() == 1);

        List<AppBootstrapResponse.Floor> floors = new ArrayList<>();
        for (ParkingArea area : areas) {
            // 草稿楼层不参与下发，发布后 App 才能看到
            if (!"PUBLISHED".equals(area.getNavStatus())) {
                continue;
            }
            floors.add(toFloorDto(lotCode, area));
        }
        dto.setFloors(floors);
        String entryFloor = lot.getEntryFloorId();
        if (!StringUtils.hasText(entryFloor) && !areas.isEmpty()) {
            entryFloor = floorCode(areas.get(0));
        }
        dto.setEntryFloorId(entryFloor);
        return dto;
    }

    private AppBootstrapResponse.Floor toFloorDto(String lotCode, ParkingArea area) {
        String floorId = floorCode(area);
        AppBootstrapResponse.Floor floor = new AppBootstrapResponse.Floor();
        floor.setId(floorId);
        floor.setName(StringUtils.hasText(area.getAreaName()) ? area.getAreaName() : floorId);
        floor.setSort(area.getSort() == null ? 0 : area.getSort());
        floor.setEntryNodeCode(area.getEntryNodeCode());
        floor.setExitNodeCode(area.getExitNodeCode());
        floor.setNavStatus(area.getNavStatus());
        if (area.getImageUrl() != null || area.getPlanWidthPx() != null || area.getMetersPerPx() != null) {
            AppBootstrapResponse.Plan plan = new AppBootstrapResponse.Plan();
            plan.setImageUrl(area.getImageUrl());
            plan.setWidthPx(area.getPlanWidthPx());
            plan.setHeightPx(area.getPlanHeightPx());
            plan.setMetersPerPx(area.getMetersPerPx() == null ? null : area.getMetersPerPx().doubleValue());
            floor.setPlan(plan);
        }

        List<ParkingSpace> spaces = spaceMapper.selectByAreaId(area.getId());
        List<IndoorNode> nodes = nodeMapper.selectByAreaId(area.getId());
        Map<Long, String> nodeCodeBySpace = nodes.stream()
                .filter(n -> "SPOT".equals(n.getNodeType()) && n.getSpaceId() != null)
                .collect(Collectors.toMap(IndoorNode::getSpaceId, IndoorNode::getNodeCode, (a, b) -> a));
        Map<Long, String> codeById = nodes.stream()
                .collect(Collectors.toMap(IndoorNode::getId, IndoorNode::getNodeCode, (a, b) -> a));
        Map<Long, String> spaceCodeById = spaces.stream()
                .collect(Collectors.toMap(ParkingSpace::getId, ParkingSpace::getSpaceNo, (a, b) -> a));

        List<AppBootstrapResponse.Spot> spots = new ArrayList<>();
        for (ParkingSpace space : spaces) {
            AppBootstrapResponse.Spot spot = new AppBootstrapResponse.Spot();
            spot.setId(spotId(lotCode, floorId, space.getSpaceNo()));
            spot.setCode(space.getSpaceNo());
            spot.setX(space.getXCoordinate() == null ? 0 : space.getXCoordinate().doubleValue());
            spot.setY(space.getYCoordinate() == null ? 0 : space.getYCoordinate().doubleValue());
            spot.setWidth(space.getWidth() == null ? 4.6 : space.getWidth().doubleValue());
            spot.setHeight(space.getHeight() == null ? 7.0 : space.getHeight().doubleValue());
            spot.setType(space.getSpaceType());
            spot.setNearElevator(space.getNearElevator() != null && space.getNearElevator() == 1);
            spot.setPositionDesc(space.getPositionDesc());
            String nodeCode = StringUtils.hasText(space.getNodeCode())
                    ? space.getNodeCode() : nodeCodeBySpace.get(space.getId());
            spot.setNodeCode(nodeCode);
            spot.setStatus(mapSpotStatus(space.getStatus()));
            spots.add(spot);
        }
        floor.setSpots(spots);

        floor.setNodes(nodes.stream().map(node -> {
            AppBootstrapResponse.Node item = new AppBootstrapResponse.Node();
            item.setCode(node.getNodeCode());
            item.setType(node.getNodeType());
            item.setX(node.getX() == null ? 0 : node.getX().doubleValue());
            item.setY(node.getY() == null ? 0 : node.getY().doubleValue());
            item.setSpotCode(node.getSpaceId() == null ? null : spaceCodeById.get(node.getSpaceId()));
            item.setLabel(node.getLabel());
            return item;
        }).toList());

        floor.setEdges(edgeMapper.selectByAreaId(area.getId()).stream()
                .filter(edge -> codeById.containsKey(edge.getFromNodeId()) && codeById.containsKey(edge.getToNodeId()))
                .map(edge -> {
                    AppBootstrapResponse.Edge item = new AppBootstrapResponse.Edge();
                    item.setFrom(codeById.get(edge.getFromNodeId()));
                    item.setTo(codeById.get(edge.getToNodeId()));
                    item.setDistanceM(edge.getDistanceM() == null ? null : edge.getDistanceM().doubleValue());
                    return item;
                }).toList());

        floor.setLandmarks(landmarkMapper.selectByAreaId(area.getId()).stream().map(landmark -> {
            AppBootstrapResponse.Landmark item = new AppBootstrapResponse.Landmark();
            item.setType(landmark.getType());
            item.setX(landmark.getX() == null ? 0 : landmark.getX().doubleValue());
            item.setY(landmark.getY() == null ? 0 : landmark.getY().doubleValue());
            item.setWidth(landmark.getWidth() == null ? null : landmark.getWidth().doubleValue());
            item.setHeight(landmark.getHeight() == null ? null : landmark.getHeight().doubleValue());
            item.setLabel(landmark.getLabel());
            return item;
        }).toList());

        floor.setBeacons(beaconMapper.selectByAreaId(area.getId()).stream()
                .filter(b -> b.getDeleted() == null || b.getDeleted() == 0)
                .map(beacon -> {
                    AppBootstrapResponse.BeaconDto item = new AppBootstrapResponse.BeaconDto();
                    item.setUuid(beacon.getUuid());
                    item.setMajor(beacon.getMajor());
                    item.setMinor(beacon.getMinor());
                    item.setX(beacon.getX() == null ? 0 : beacon.getX().doubleValue());
                    item.setY(beacon.getY() == null ? 0 : beacon.getY().doubleValue());
                    item.setTxPower(beacon.getTxPower() == null ? -59 : beacon.getTxPower());
                    return item;
                }).toList());
        return floor;
    }

    // ---------------------------------------------------------------- 状态包

    /** 状态包指纹：配置版本 + 行数 + 最后更新时间，配置或状态任一变化都会使 ETag 失效 */
    public String statusFingerprint() {
        Map<String, Object> fingerprint = spaceMapper.statusFingerprint();
        Object total = fingerprint == null ? null : fingerprint.get("total");
        Object lastUpdate = fingerprint == null ? null : fingerprint.get("lastUpdate");
        long rev = syncRevService.currentRev();
        return "\"" + rev + "-" + total + "-"
                + (lastUpdate == null ? "0" : lastUpdate.toString().replace(" ", "T")) + "\"";
    }

    public AppStatusResponse status(Long userId) {
        Map<Long, Long> ownerBySpace = reservationMapper.selectAllActive().stream()
                .collect(Collectors.toMap(SpaceReservation::getSpaceId, SpaceReservation::getUserId, (a, b) -> a));
        List<AppStatusResponse.SpotStatus> items = new ArrayList<>();
        for (ParkingLot lot : lotMapper.selectAppLots()) {
            for (ParkingArea area : areaMapper.selectByLotId(lot.getId())) {
                String floorId = floorCode(area);
                for (ParkingSpace space : spaceMapper.selectByAreaId(area.getId())) {
                    items.add(new AppStatusResponse.SpotStatus(
                            spotId(lot.getLotCode(), floorId, space.getSpaceNo()),
                            statusOf(space, ownerBySpace, userId)));
                }
            }
        }
        AppStatusResponse response = new AppStatusResponse();
        response.setRev(syncRevService.currentRev());
        response.setServerTime(System.currentTimeMillis());
        response.setSpots(items);
        return response;
    }

    // ---------------------------------------------------------------- 工具

    private String statusOf(ParkingSpace space, Map<Long, Long> ownerBySpace, Long viewerId) {
        Long ownerId = ownerBySpace.get(space.getId());
        if (ownerId != null) {
            return viewerId != null && ownerId.equals(viewerId) ? "RESERVED_MINE" : "RESERVED_OTHER";
        }
        return mapSpotStatus(space.getStatus());
    }

    private String mapSpotStatus(String status) {
        if ("FREE".equals(status)) {
            return "FREE";
        }
        if ("RESERVED".equals(status)) {
            return "RESERVED_OTHER";
        }
        return "OCCUPIED";
    }

    public static String floorCode(ParkingArea area) {
        if (StringUtils.hasText(area.getAreaCode())) {
            return area.getAreaCode();
        }
        if (StringUtils.hasText(area.getFloorNo())) {
            return area.getFloorNo();
        }
        return String.valueOf(area.getId());
    }

    public static String spotId(String lotCode, String floorId, String spaceNo) {
        return (lotCode == null ? "" : lotCode) + "_" + (floorId == null ? "" : floorId) + "_"
                + (spaceNo == null ? "" : spaceNo);
    }

    private List<String> splitTags(String tags) {
        if (!StringUtils.hasText(tags)) {
            return new ArrayList<>();
        }
        return Arrays.stream(tags.split("\\|"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
