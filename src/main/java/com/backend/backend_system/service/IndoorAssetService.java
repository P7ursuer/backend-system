package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.dto.indoor.IndoorGraphDto;
import com.backend.backend_system.dto.indoor.IndoorPlanRequest;
import com.backend.backend_system.entity.*;
import com.backend.backend_system.mapper.*;
import com.backend.backend_system.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 室内导航资产配置：平面图、路网、设施，以及发布前的强制校验。
 *
 * 所有写入都会递增全局 rev 并回写到被改记录，App 通过 /api/app/bootstrap 拉取。
 */
@Service
@RequiredArgsConstructor
public class IndoorAssetService {

    private static final Set<String> NODE_TYPES = Set.of(
            "CORRIDOR", "SPOT", "ENTRANCE", "EXIT", "ELEVATOR", "STAIRS", "POI");
    private static final Set<String> LANDMARK_TYPES = Set.of(
            "ENTRANCE", "EXIT", "ELEVATOR", "STAIRS", "PILLAR", "POI");

    private final ParkingAreaMapper areaMapper;
    private final ParkingLotMapper lotMapper;
    private final ParkingSpaceMapper spaceMapper;
    private final IndoorNodeMapper nodeMapper;
    private final IndoorEdgeMapper edgeMapper;
    private final IndoorLandmarkMapper landmarkMapper;
    private final BeaconMapper beaconMapper;
    private final SysOperLogMapper operLogMapper;
    private final SyncRevService syncRevService;

    // ---------------------------------------------------------------- 平面图

    public ParkingArea requireArea(Long areaId) {
        ParkingArea area = areaMapper.findById(areaId);
        if (area == null) {
            throw new BusinessException("楼层不存在或已删除");
        }
        return area;
    }

    public ParkingArea getPlan(Long areaId) {
        return requireArea(areaId);
    }

    @Transactional
    public ParkingArea savePlan(Long areaId, IndoorPlanRequest request) {
        ParkingArea area = requireArea(areaId);
        long rev = syncRevService.nextRev();
        if (StringUtils.hasText(request.getImageUrl())) {
            area.setImageUrl(request.getImageUrl());
        }
        if (request.getPlanWidthPx() != null) {
            area.setPlanWidthPx(request.getPlanWidthPx());
        }
        if (request.getPlanHeightPx() != null) {
            area.setPlanHeightPx(request.getPlanHeightPx());
        }
        if (request.getMetersPerPx() != null) {
            area.setMetersPerPx(request.getMetersPerPx());
        }
        if (StringUtils.hasText(request.getEntryNodeCode())) {
            area.setEntryNodeCode(request.getEntryNodeCode().trim());
        }
        if (StringUtils.hasText(request.getExitNodeCode())) {
            area.setExitNodeCode(request.getExitNodeCode().trim());
        }
        area.setRev(rev);
        areaMapper.updatePlan(area);
        return areaMapper.findById(areaId);
    }

    // ---------------------------------------------------------------- 路网读写

    public IndoorGraphDto getGraph(Long areaId) {
        requireArea(areaId);
        IndoorGraphDto dto = new IndoorGraphDto();
        dto.setAreaId(areaId);

        List<IndoorNode> nodes = nodeMapper.selectByAreaId(areaId);
        Map<Long, IndoorNode> nodeById = nodes.stream()
                .collect(Collectors.toMap(IndoorNode::getId, n -> n));
        Map<Long, ParkingSpace> spaceById = spaceMapper.selectByAreaId(areaId).stream()
                .collect(Collectors.toMap(ParkingSpace::getId, s -> s));

        dto.setNodes(nodes.stream().map(node -> {
            IndoorGraphDto.Node item = new IndoorGraphDto.Node();
            item.setNodeCode(node.getNodeCode());
            item.setNodeType(node.getNodeType());
            item.setX(node.getX());
            item.setY(node.getY());
            item.setSpaceId(node.getSpaceId());
            if (node.getSpaceId() != null && spaceById.containsKey(node.getSpaceId())) {
                item.setSpaceNo(spaceById.get(node.getSpaceId()).getSpaceNo());
            }
            item.setLabel(node.getLabel());
            return item;
        }).toList());

        dto.setEdges(edgeMapper.selectByAreaId(areaId).stream()
                .filter(edge -> nodeById.containsKey(edge.getFromNodeId())
                        && nodeById.containsKey(edge.getToNodeId()))
                .map(edge -> {
                    IndoorGraphDto.Edge item = new IndoorGraphDto.Edge();
                    item.setFrom(nodeById.get(edge.getFromNodeId()).getNodeCode());
                    item.setTo(nodeById.get(edge.getToNodeId()).getNodeCode());
                    item.setDistanceM(edge.getDistanceM());
                    return item;
                }).toList());

        dto.setLandmarks(landmarkMapper.selectByAreaId(areaId).stream().map(landmark -> {
            IndoorGraphDto.Landmark item = new IndoorGraphDto.Landmark();
            item.setType(landmark.getType());
            item.setX(landmark.getX());
            item.setY(landmark.getY());
            item.setWidth(landmark.getWidth());
            item.setHeight(landmark.getHeight());
            item.setLabel(landmark.getLabel());
            return item;
        }).toList());

        dto.setSpots(spaceMapper.selectByAreaId(areaId).stream().map(space -> {
            IndoorGraphDto.Spot item = new IndoorGraphDto.Spot();
            item.setId(space.getId());
            item.setCode(space.getSpaceNo());
            item.setX(space.getXCoordinate());
            item.setY(space.getYCoordinate());
            item.setWidth(space.getWidth());
            item.setHeight(space.getHeight());
            item.setType(space.getSpaceType());
            item.setNodeCode(space.getNodeCode());
            item.setNearElevator(space.getNearElevator());
            item.setPositionDesc(space.getPositionDesc());
            return item;
        }).toList());
        return dto;
    }

    @Transactional
    public IndoorGraphDto saveGraph(Long areaId, IndoorGraphDto dto) {
        ParkingArea area = requireArea(areaId);
        validateBasic(dto);
        long rev = syncRevService.nextRev();
        writeGraph(area, dto, rev);
        return getGraph(areaId);
    }

    private void writeGraph(ParkingArea area, IndoorGraphDto dto, long rev) {
        Long areaId = area.getId();
        List<ParkingSpace> spaces = spaceMapper.selectByAreaId(areaId);
        Map<String, ParkingSpace> spaceByNo = spaces.stream()
                .collect(Collectors.toMap(ParkingSpace::getSpaceNo, s -> s, (a, b) -> a));

        // 路网整体替换：节点/边/设施先物理删除，再按新定义写入（唯一键不允许软删残留）
        edgeMapper.deleteByAreaId(areaId);
        nodeMapper.deleteByAreaId(areaId);
        landmarkMapper.deleteByAreaId(areaId);
        spaceMapper.clearNodeCodeByArea(areaId, rev);

        Map<String, Long> nodeIdByCode = new HashMap<>();
        for (IndoorGraphDto.Node item : dto.getNodes()) {
            IndoorNode node = new IndoorNode();
            node.setAreaId(areaId);
            node.setNodeCode(item.getNodeCode().trim());
            node.setNodeType(item.getNodeType());
            node.setX(item.getX());
            node.setY(item.getY());
            node.setLabel(trimToNull(item.getLabel()));
            Long spaceId = item.getSpaceId();
            if (spaceId == null && StringUtils.hasText(item.getSpaceNo())) {
                ParkingSpace space = spaceByNo.get(item.getSpaceNo().trim());
                spaceId = space == null ? null : space.getId();
            }
            node.setSpaceId(spaceId);
            node.setRev(rev);
            nodeMapper.insert(node);
            nodeIdByCode.put(node.getNodeCode(), node.getId());
            if (spaceId != null) {
                spaceMapper.updateNodeCode(spaceId, node.getNodeCode(), rev);
            }
        }

        Set<String> edgeKeys = new HashSet<>();
        for (IndoorGraphDto.Edge item : dto.getEdges()) {
            Long fromId = nodeIdByCode.get(item.getFrom());
            Long toId = nodeIdByCode.get(item.getTo());
            if (fromId == null || toId == null) {
                throw new BusinessException("路网边引用了不存在的节点：" + item.getFrom() + " → " + item.getTo());
            }
            if (fromId.equals(toId)) {
                throw new BusinessException("不允许自环边：" + item.getFrom());
            }
            String key = fromId + ":" + toId;
            if (!edgeKeys.add(key)) {
                continue;
            }
            IndoorEdge edge = new IndoorEdge();
            edge.setAreaId(areaId);
            edge.setFromNodeId(fromId);
            edge.setToNodeId(toId);
            edge.setDistanceM(item.getDistanceM());
            edge.setRev(rev);
            edgeMapper.insert(edge);
        }

        for (IndoorGraphDto.Landmark item : dto.getLandmarks()) {
            IndoorLandmark landmark = new IndoorLandmark();
            landmark.setAreaId(areaId);
            landmark.setType(item.getType());
            landmark.setX(item.getX());
            landmark.setY(item.getY());
            landmark.setWidth(item.getWidth());
            landmark.setHeight(item.getHeight());
            landmark.setLabel(trimToNull(item.getLabel()));
            landmark.setRev(rev);
            landmarkMapper.insert(landmark);
        }

        // 路网保存后回到草稿态：必须重新发布校验通过，App 才继续使用新路网
        areaMapper.updateNavStatus(areaId, "DRAFT", rev);
    }

    private void validateBasic(IndoorGraphDto dto) {
        Set<String> codes = new HashSet<>();
        for (IndoorGraphDto.Node node : dto.getNodes()) {
            if (!StringUtils.hasText(node.getNodeCode())) {
                throw new BusinessException("节点编码不能为空");
            }
            String code = node.getNodeCode().trim();
            if (!codes.add(code)) {
                throw new BusinessException("节点编码重复：" + code);
            }
            if (!NODE_TYPES.contains(node.getNodeType())) {
                throw new BusinessException("节点 " + code + " 的类型不合法：" + node.getNodeType());
            }
            if (node.getX() == null || node.getY() == null) {
                throw new BusinessException("节点 " + code + " 缺少坐标");
            }
        }
        for (IndoorGraphDto.Edge edge : dto.getEdges()) {
            if (!codes.contains(edge.getFrom()) || !codes.contains(edge.getTo())) {
                throw new BusinessException("路网边引用了不存在的节点：" + edge.getFrom() + " → " + edge.getTo());
            }
            if (edge.getFrom().equals(edge.getTo())) {
                throw new BusinessException("不允许自环边：" + edge.getFrom());
            }
        }
        for (IndoorGraphDto.Landmark landmark : dto.getLandmarks()) {
            if (!LANDMARK_TYPES.contains(landmark.getType())) {
                throw new BusinessException("设施类型不合法：" + landmark.getType());
            }
        }
    }

    // ---------------------------------------------------------------- 发布校验

    public List<Map<String, Object>> validate(Long areaId) {
        ParkingArea area = requireArea(areaId);
        List<IndoorNode> nodes = nodeMapper.selectByAreaId(areaId);
        List<IndoorEdge> edges = edgeMapper.selectByAreaId(areaId);
        List<ParkingSpace> spaces = spaceMapper.selectByAreaId(areaId);
        List<Map<String, Object>> issues = new ArrayList<>();

        Map<String, IndoorNode> byCode = nodes.stream()
                .collect(Collectors.toMap(IndoorNode::getNodeCode, n -> n, (a, b) -> a));
        Map<Long, String> codeById = nodes.stream()
                .collect(Collectors.toMap(IndoorNode::getId, IndoorNode::getNodeCode, (a, b) -> a));

        List<IndoorNode> entrances = nodes.stream().filter(n -> "ENTRANCE".equals(n.getNodeType())).toList();
        List<IndoorNode> exits = nodes.stream().filter(n -> "EXIT".equals(n.getNodeType())).toList();
        if (entrances.size() != 1) {
            issues.add(issue("BLOCK", "ENTRANCE", "每个楼层必须且只能有一个 ENTRANCE 节点，当前 " + entrances.size() + " 个"));
        }
        if (exits.size() != 1) {
            issues.add(issue("BLOCK", "EXIT", "每个楼层必须且只能有一个 EXIT 节点，当前 " + exits.size() + " 个"));
        }
        if (spaces.isEmpty()) {
            issues.add(issue("BLOCK", "SPOTS", "该楼层还没有车位，无法发布"));
        }

        // 车位覆盖率：必须存在绑定该车位的 SPOT 节点
        Set<Long> coveredSpaceIds = nodes.stream()
                .filter(n -> "SPOT".equals(n.getNodeType()) && n.getSpaceId() != null)
                .map(IndoorNode::getSpaceId)
                .collect(Collectors.toSet());
        List<String> uncovered = spaces.stream()
                .filter(s -> !coveredSpaceIds.contains(s.getId()))
                .map(ParkingSpace::getSpaceNo)
                .toList();
        if (!uncovered.isEmpty()) {
            issues.add(issue("BLOCK", "COVERAGE",
                    "以下车位没有绑定 SPOT 节点：" + joinLimited(uncovered)));
        }

        // 邻接表
        Map<String, List<String>> forward = new HashMap<>();
        Map<String, List<String>> reverse = new HashMap<>();
        for (IndoorEdge edge : edges) {
            String from = codeById.get(edge.getFromNodeId());
            String to = codeById.get(edge.getToNodeId());
            if (from == null || to == null) {
                continue;
            }
            forward.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            reverse.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
        }

        List<String> spotCodes = nodes.stream()
                .filter(n -> "SPOT".equals(n.getNodeType()))
                .map(IndoorNode::getNodeCode)
                .toList();
        if (entrances.size() == 1) {
            Set<String> reachable = bfs(entrances.get(0).getNodeCode(), forward);
            List<String> unreachable = spotCodes.stream().filter(c -> !reachable.contains(c)).toList();
            if (!unreachable.isEmpty()) {
                issues.add(issue("BLOCK", "CONNECTIVITY",
                        "从入口出发存在不可达车位：" + joinLimited(unreachable)));
            }
        }
        if (exits.size() == 1) {
            Set<String> canReachExit = bfs(exits.get(0).getNodeCode(), reverse);
            List<String> stuck = spotCodes.stream().filter(c -> !canReachExit.contains(c)).toList();
            if (!stuck.isEmpty()) {
                issues.add(issue("BLOCK", "EXIT_REACHABLE",
                        "以下车位无法到达出口：" + joinLimited(stuck)));
            }
        }

        // 坐标越界
        BigDecimal maxX = null;
        BigDecimal maxY = null;
        if (area.getPlanWidthPx() != null && area.getPlanHeightPx() != null && area.getMetersPerPx() != null) {
            maxX = BigDecimal.valueOf(area.getPlanWidthPx()).multiply(area.getMetersPerPx());
            maxY = BigDecimal.valueOf(area.getPlanHeightPx()).multiply(area.getMetersPerPx());
        } else {
            issues.add(issue("WARN", "PLAN", "楼层尚未标定平面图与比例尺，无法校验坐标越界"));
        }
        if (maxX != null) {
            List<String> outOfBounds = new ArrayList<>();
            for (IndoorNode node : nodes) {
                if (node.getX().compareTo(BigDecimal.ZERO) < 0 || node.getY().compareTo(BigDecimal.ZERO) < 0
                        || node.getX().compareTo(maxX) > 0 || node.getY().compareTo(maxY) > 0) {
                    outOfBounds.add(node.getNodeCode());
                }
            }
            for (ParkingSpace space : spaces) {
                if (space.getXCoordinate() == null || space.getYCoordinate() == null) {
                    continue;
                }
                BigDecimal x = space.getXCoordinate().add(nvl(space.getWidth()));
                BigDecimal y = space.getYCoordinate().add(nvl(space.getHeight()));
                if (space.getXCoordinate().compareTo(BigDecimal.ZERO) < 0 || space.getYCoordinate().compareTo(BigDecimal.ZERO) < 0
                        || x.compareTo(maxX) > 0 || y.compareTo(maxY) > 0) {
                    outOfBounds.add("车位 " + space.getSpaceNo());
                }
            }
            if (!outOfBounds.isEmpty()) {
                issues.add(issue("BLOCK", "BOUNDS", "以下元素超出平面图范围：" + joinLimited(outOfBounds)));
            }
        }

        if (StringUtils.hasText(area.getEntryNodeCode()) && !byCode.containsKey(area.getEntryNodeCode())) {
            issues.add(issue("BLOCK", "ENTRY_NODE", "楼层入口节点 " + area.getEntryNodeCode() + " 不存在"));
        }
        if (StringUtils.hasText(area.getExitNodeCode()) && !byCode.containsKey(area.getExitNodeCode())) {
            issues.add(issue("BLOCK", "EXIT_NODE", "楼层出口节点 " + area.getExitNodeCode() + " 不存在"));
        }
        if (beaconMapper.selectByAreaId(areaId).isEmpty()) {
            issues.add(issue("WARN", "BEACON", "该楼层尚未登记信标，室内定位不可用"));
        }
        return issues;
    }

    @Transactional
    public List<Map<String, Object>> publish(Long areaId) {
        ParkingArea area = requireArea(areaId);
        List<Map<String, Object>> issues = validate(areaId);
        List<String> blockers = issues.stream()
                .filter(i -> "BLOCK".equals(i.get("level")))
                .map(i -> String.valueOf(i.get("message")))
                .toList();
        if (!blockers.isEmpty()) {
            throw new BusinessException("发布校验未通过：" + String.join("；", blockers));
        }
        long rev = syncRevService.nextRev();
        areaMapper.updateNavStatus(areaId, "PUBLISHED", rev);
        lotMapper.touchNavEnabled(area.getLotId(), area.getAreaCode(), rev);

        SysOperLog operLog = new SysOperLog();
        operLog.setTitle("发布室内导航");
        operLog.setBusinessType("INDOOR_PUBLISH");
        operLog.setMethod("IndoorAssetService.publish");
        operLog.setRequestMethod("POST");
        operLog.setOperName(SecurityUtils.getUsername());
        operLog.setOperUrl("/api/indoor/areas/" + areaId + "/publish");
        operLog.setOperParam("areaId=" + areaId + ",rev=" + rev);
        operLog.setStatus(0);
        operLogMapper.insert(operLog);
        return issues;
    }

    // ---------------------------------------------------------------- 批量导入 / 自动生成

    @Transactional
    public Map<String, Object> importGraph(Long areaId, IndoorGraphDto dto, String csv) {
        requireArea(areaId);
        IndoorGraphDto target = dto == null ? new IndoorGraphDto() : dto;
        List<Map<String, Object>> errors = new ArrayList<>();
        if (StringUtils.hasText(csv)) {
            parseCsv(csv, target, errors);
        }
        if (!errors.isEmpty()) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("imported", false);
            result.put("errors", errors);
            return result;
        }
        IndoorGraphDto saved = saveGraph(areaId, target);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("imported", true);
        result.put("nodeCount", saved.getNodes().size());
        result.put("edgeCount", saved.getEdges().size());
        result.put("landmarkCount", saved.getLandmarks().size());
        return result;
    }

    private void parseCsv(String csv, IndoorGraphDto dto, List<Map<String, Object>> errors) {
        String section = "NODES";
        String[] lines = csv.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("[")) {
                section = line.replaceAll("[\\[\\]]", "").trim().toUpperCase(Locale.ROOT);
                continue;
            }
            String[] cells = line.split(",", -1);
            for (int c = 0; c < cells.length; c++) {
                cells[c] = cells[c].trim();
            }
            try {
                switch (section) {
                    case "NODES" -> {
                        if (cells[0].equalsIgnoreCase("nodeCode")) {
                            continue;
                        }
                        if (cells.length < 4) {
                            throw new IllegalArgumentException("节点行至少需要 nodeCode,type,x,y");
                        }
                        IndoorGraphDto.Node node = new IndoorGraphDto.Node();
                        node.setNodeCode(cells[0]);
                        node.setNodeType(cells[1].toUpperCase(Locale.ROOT));
                        node.setX(new BigDecimal(cells[2]));
                        node.setY(new BigDecimal(cells[3]));
                        if (cells.length > 4 && !cells[4].isEmpty()) {
                            node.setSpaceNo(cells[4]);
                        }
                        if (cells.length > 5 && !cells[5].isEmpty()) {
                            node.setLabel(cells[5]);
                        }
                        dto.getNodes().add(node);
                    }
                    case "EDGES" -> {
                        if (cells[0].equalsIgnoreCase("from")) {
                            continue;
                        }
                        if (cells.length < 2) {
                            throw new IllegalArgumentException("边行至少需要 from,to");
                        }
                        IndoorGraphDto.Edge edge = new IndoorGraphDto.Edge();
                        edge.setFrom(cells[0]);
                        edge.setTo(cells[1]);
                        dto.getEdges().add(edge);
                    }
                    case "LANDMARKS" -> {
                        if (cells[0].equalsIgnoreCase("type")) {
                            continue;
                        }
                        if (cells.length < 3) {
                            throw new IllegalArgumentException("设施行至少需要 type,x,y");
                        }
                        IndoorGraphDto.Landmark landmark = new IndoorGraphDto.Landmark();
                        landmark.setType(cells[0].toUpperCase(Locale.ROOT));
                        landmark.setX(new BigDecimal(cells[1]));
                        landmark.setY(new BigDecimal(cells[2]));
                        if (cells.length > 3 && !cells[3].isEmpty()) {
                            landmark.setWidth(new BigDecimal(cells[3]));
                        }
                        if (cells.length > 4 && !cells[4].isEmpty()) {
                            landmark.setHeight(new BigDecimal(cells[4]));
                        }
                        if (cells.length > 5) {
                            landmark.setLabel(cells[5]);
                        }
                        dto.getLandmarks().add(landmark);
                    }
                    default -> {
                    }
                }
            } catch (Exception e) {
                Map<String, Object> error = new LinkedHashMap<>();
                error.put("line", i + 1);
                error.put("content", line);
                error.put("reason", e.getMessage());
                errors.add(error);
            }
        }
    }

    /**
     * 按车位自动生成路网：每排一条单行道，排间蛇形连接，入口在首排起点、出口在末排终点。
     */
    @Transactional
    public IndoorGraphDto autoGenerate(Long areaId) {
        requireArea(areaId);
        List<ParkingSpace> spaces = spaceMapper.selectByAreaId(areaId).stream()
                .filter(s -> s.getXCoordinate() != null && s.getYCoordinate() != null)
                .toList();
        if (spaces.isEmpty()) {
            throw new BusinessException("该楼层没有可用于生成路网的车位坐标");
        }

        Map<String, List<ParkingSpace>> rows = new TreeMap<>();
        for (ParkingSpace space : spaces) {
            String key = String.format("%08.2f", space.getYCoordinate().doubleValue());
            rows.computeIfAbsent(key, k -> new ArrayList<>()).add(space);
        }

        IndoorGraphDto dto = new IndoorGraphDto();
        dto.setAreaId(areaId);
        List<String> connectionTail = new ArrayList<>();
        int rowIndex = 0;
        String entryCode = null;
        String exitCode = null;

        for (List<ParkingSpace> row : rows.values()) {
            row.sort(Comparator.comparing(s -> s.getXCoordinate().doubleValue()));
            boolean leftToRight = rowIndex % 2 == 0;
            List<String> chain = new ArrayList<>();
            int idx = 0;
            for (ParkingSpace space : row) {
                double centerX = space.getXCoordinate().doubleValue() + nvl(space.getWidth()).doubleValue() / 2;
                double baseY = space.getYCoordinate().doubleValue() + nvl(space.getHeight()).doubleValue();
                double aisleY = baseY + 1.2;

                IndoorGraphDto.Node corridor = new IndoorGraphDto.Node();
                corridor.setNodeCode("C_" + rowIndex + "_" + idx);
                corridor.setNodeType("CORRIDOR");
                corridor.setX(BigDecimal.valueOf(centerX));
                corridor.setY(BigDecimal.valueOf(aisleY));
                dto.getNodes().add(corridor);
                chain.add(corridor.getNodeCode());

                IndoorGraphDto.Node spot = new IndoorGraphDto.Node();
                spot.setNodeCode("P_" + space.getSpaceNo());
                spot.setNodeType("SPOT");
                spot.setX(BigDecimal.valueOf(centerX));
                spot.setY(BigDecimal.valueOf(baseY + 0.2));
                spot.setSpaceNo(space.getSpaceNo());
                dto.getNodes().add(spot);

                IndoorGraphDto.Edge toCorridor = new IndoorGraphDto.Edge();
                toCorridor.setFrom(spot.getNodeCode());
                toCorridor.setTo(corridor.getNodeCode());
                dto.getEdges().add(toCorridor);
                IndoorGraphDto.Edge toSpot = new IndoorGraphDto.Edge();
                toSpot.setFrom(corridor.getNodeCode());
                toSpot.setTo(spot.getNodeCode());
                dto.getEdges().add(toSpot);
                idx++;
            }
            if (!leftToRight) {
                Collections.reverse(chain);
            }
            for (int i = 0; i + 1 < chain.size(); i++) {
                IndoorGraphDto.Edge edge = new IndoorGraphDto.Edge();
                edge.setFrom(chain.get(i));
                edge.setTo(chain.get(i + 1));
                dto.getEdges().add(edge);
            }
            if (connectionTail.isEmpty()) {
                entryCode = chain.get(0);
            } else {
                IndoorGraphDto.Edge link = new IndoorGraphDto.Edge();
                link.setFrom(connectionTail.get(0));
                link.setTo(chain.get(0));
                dto.getEdges().add(link);
            }
            connectionTail = List.of(chain.get(chain.size() - 1));
            exitCode = chain.get(chain.size() - 1);
            rowIndex++;
        }

        IndoorGraphDto.Node entry = new IndoorGraphDto.Node();
        entry.setNodeCode("N_ENTRY");
        entry.setNodeType("ENTRANCE");
        entry.setX(BigDecimal.valueOf(1));
        entry.setY(entryY(dto, entryCode));
        entry.setLabel("入口");
        dto.getNodes().add(entry);
        IndoorGraphDto.Edge entryEdge = new IndoorGraphDto.Edge();
        entryEdge.setFrom(entry.getNodeCode());
        entryEdge.setTo(entryCode);
        dto.getEdges().add(entryEdge);

        IndoorGraphDto.Node exit = new IndoorGraphDto.Node();
        exit.setNodeCode("N_EXIT");
        exit.setNodeType("EXIT");
        exit.setX(BigDecimal.valueOf(1));
        exit.setY(exitY(dto, exitCode));
        exit.setLabel("出口");
        dto.getNodes().add(exit);
        IndoorGraphDto.Edge exitEdge = new IndoorGraphDto.Edge();
        exitEdge.setFrom(exitCode);
        exitEdge.setTo(exit.getNodeCode());
        dto.getEdges().add(exitEdge);

        IndoorGraphDto.Landmark entryLandmark = new IndoorGraphDto.Landmark();
        entryLandmark.setType("ENTRANCE");
        entryLandmark.setX(entry.getX());
        entryLandmark.setY(entry.getY());
        entryLandmark.setLabel("入口");
        dto.getLandmarks().add(entryLandmark);
        IndoorGraphDto.Landmark exitLandmark = new IndoorGraphDto.Landmark();
        exitLandmark.setType("EXIT");
        exitLandmark.setX(exit.getX());
        exitLandmark.setY(exit.getY());
        exitLandmark.setLabel("出口");
        dto.getLandmarks().add(exitLandmark);

        IndoorPlanRequest plan = new IndoorPlanRequest();
        plan.setEntryNodeCode(entry.getNodeCode());
        plan.setExitNodeCode(exit.getNodeCode());
        savePlan(areaId, plan);
        return saveGraph(areaId, dto);
    }

    private BigDecimal entryY(IndoorGraphDto dto, String code) {
        return dto.getNodes().stream().filter(n -> n.getNodeCode().equals(code))
                .findFirst().map(IndoorGraphDto.Node::getY).orElse(BigDecimal.ZERO);
    }

    private BigDecimal exitY(IndoorGraphDto dto, String code) {
        return entryY(dto, code);
    }

    // ---------------------------------------------------------------- 工具

    private Set<String> bfs(String start, Map<String, List<String>> adjacency) {
        Set<String> visited = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String next : adjacency.getOrDefault(current, List.of())) {
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private Map<String, Object> issue(String level, String code, String message) {
        Map<String, Object> issue = new LinkedHashMap<>();
        issue.put("level", level);
        issue.put("code", code);
        issue.put("message", message);
        return issue;
    }

    private String joinLimited(List<String> items) {
        if (items.size() <= 12) {
            return String.join("、", items);
        }
        return String.join("、", items.subList(0, 12)) + " 等 " + items.size() + " 项";
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
