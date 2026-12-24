<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-select v-model="selectedLotId" placeholder="停车场" style="width: 200px" @change="loadAreas">
        <el-option v-for="lot in lots" :key="lot.id" :label="lot.lotName" :value="lot.id" />
      </el-select>
      <el-select v-model="selectedAreaId" placeholder="楼层" style="width: 160px" @change="loadGraph">
        <el-option v-for="area in areas" :key="area.id" :label="area.areaName" :value="area.id" />
      </el-select>
      <el-button :disabled="!selectedAreaId" @click="loadGraph">刷新</el-button>
      <el-button type="primary" :disabled="!selectedAreaId" :loading="saving" @click="saveGraph">保存路网</el-button>
      <el-button :disabled="!selectedAreaId" @click="validateGraph">预检</el-button>
      <el-button v-perm="'indoor:graph:publish'" type="success" :disabled="!selectedAreaId" @click="publishGraph">
        发布导航
      </el-button>
      <el-button :disabled="!selectedAreaId" @click="autoGenerate">按车位生成路网</el-button>
      <el-button :disabled="!selectedAreaId" @click="importDialog.visible = true">批量导入</el-button>
      <el-button :disabled="!selectedAreaId" @click="openPlan">平面图设置</el-button>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <span class="page-title">室内地图编辑器</span>
        <span class="text-muted">
          节点 {{ graph.nodes.length }} · 边 {{ graph.edges.length }} · 车位 {{ graph.spots.length }} ·
          比例尺 {{ plan.metersPerPx || '-' }} m/px
        </span>
      </div>

      <div class="editor-wrap">
        <div class="editor-canvas">
          <canvas
            ref="canvasRef"
            width="980"
            height="620"
            @click="onCanvasClick"
            @mousedown="onMouseDown"
            @mousemove="onMouseMove"
            @mouseup="onMouseUp"
            @mouseleave="onMouseUp"
          />
        </div>

        <div class="editor-side">
          <el-radio-group v-model="mode" size="small" style="display: grid; gap: 6px">
            <el-radio-button value="select">选择 / 拖拽</el-radio-button>
            <el-radio-button value="add">新增节点</el-radio-button>
            <el-radio-button value="spot">绑定车位节点</el-radio-button>
            <el-radio-button value="connect">连接节点</el-radio-button>
            <el-radio-button value="landmark">添加设施</el-radio-button>
            <el-radio-button value="delete">删除节点</el-radio-button>
          </el-radio-group>

          <el-divider />

          <template v-if="mode === 'add'">
            <div class="side-label">节点类型</div>
            <el-select v-model="newNodeType" size="small" style="width: 100%">
              <el-option v-for="type in nodeTypes" :key="type.value" :label="type.label" :value="type.value" />
            </el-select>
          </template>

          <template v-if="mode === 'landmark'">
            <div class="side-label">设施类型</div>
            <el-select v-model="landmarkType" size="small" style="width: 100%">
              <el-option v-for="type in landmarkTypes" :key="type.value" :label="type.label" :value="type.value" />
            </el-select>
          </template>

          <template v-if="selectedNode">
            <el-divider />
            <div class="side-label">当前节点</div>
            <el-input v-model="selectedNode.nodeCode" size="small" disabled />
            <div class="side-label">类型</div>
            <el-select v-model="selectedNode.nodeType" size="small" style="width: 100%">
              <el-option v-for="type in nodeTypes" :key="type.value" :label="type.label" :value="type.value" />
            </el-select>
            <div class="side-label">坐标（米）</div>
            <div style="display: flex; gap: 6px">
              <el-input-number v-model="selectedNode.x" size="small" :step="0.5" :precision="2" controls-position="right" />
              <el-input-number v-model="selectedNode.y" size="small" :step="0.5" :precision="2" controls-position="right" />
            </div>
            <div class="side-label">绑定车位</div>
            <el-input v-model="selectedNode.spaceNo" size="small" placeholder="车位编号，如 A01" />
            <el-button size="small" type="danger" plain style="margin-top: 10px" @click="removeNode(selectedNode.nodeCode)">
              删除该节点及关联边
            </el-button>
          </template>

          <el-divider />
          <div class="side-label">图例</div>
          <div class="legend"><i style="background:#909399"></i>通道</div>
          <div class="legend"><i style="background:#67c23a"></i>入口</div>
          <div class="legend"><i style="background:#f56c6c"></i>出口</div>
          <div class="legend"><i style="background:#409eff"></i>电梯 / 楼梯</div>
          <div class="legend"><i style="background:#e6a23c"></i>车位 / 设施</div>
        </div>
      </div>
    </div>

    <el-dialog v-model="issuesDialog.visible" title="发布预检结果" width="640px">
      <el-alert
        v-if="!issues.length"
        type="success"
        :closable="false"
        title="校验通过：出入口、车位覆盖率、连通性与坐标范围均符合发布要求"
      />
      <el-table v-else :data="issues" border size="small">
        <el-table-column prop="level" label="级别" width="80">
          <template #default="{ row }">
            <el-tag :type="row.level === 'BLOCK' ? 'danger' : 'warning'" size="small">
              {{ row.level === 'BLOCK' ? '阻断' : '提示' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="校验项" width="150" />
        <el-table-column prop="message" label="说明" min-width="300" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="importDialog.visible" title="批量导入路网" width="640px">
      <el-alert
        type="info"
        :closable="false"
        title="CSV 以 [NODES] / [EDGES] / [LANDMARKS] 分段；节点列：nodeCode,type,x,y,spaceNo,label；边列：from,to"
        style="margin-bottom: 10px"
      />
      <el-input v-model="importDialog.csv" type="textarea" :rows="12" placeholder="[NODES]
N_ENTRY,ENTRANCE,1,13,,
N_A1,CORRIDOR,16.3,13,,
[EDGES]
N_ENTRY,N_A1
[LANDMARKS]
ELEVATOR,42,26,,,电梯厅" />
      <template #footer>
        <el-button @click="importDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="importDialog.saving" @click="submitImport">导入并保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="planDialog.visible" title="楼层平面图与比例尺" width="620px">
      <el-form label-width="110px">
        <el-form-item label="平面图">
          <div style="display: flex; align-items: center; gap: 12px">
            <el-image
              v-if="planForm.imageUrl"
              :src="planForm.imageUrl"
              :preview-src-list="[planForm.imageUrl]"
              fit="contain"
              style="width: 120px; height: 80px; border: 1px solid #ebeef5; border-radius: 4px"
            />
            <el-upload :show-file-list="false" :before-upload="handlePlanUpload" accept="image/png,image/jpeg">
              <el-button plain>上传 / 替换</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="像素尺寸">
          <div style="display: flex; gap: 8px">
            <el-input-number v-model="planForm.planWidthPx" :min="0" />
            <el-input-number v-model="planForm.planHeightPx" :min="0" />
          </div>
        </el-form-item>
        <el-form-item label="比例尺">
          <el-input-number v-model="planForm.metersPerPx" :min="0.0001" :step="0.01" :precision="4" />
          <span class="text-muted" style="margin-left: 8px">1 像素对应米数</span>
        </el-form-item>
        <el-form-item label="入口节点">
          <el-input v-model="planForm.entryNodeCode" placeholder="如 entry" />
        </el-form-item>
        <el-form-item label="出口节点">
          <el-input v-model="planForm.exitNodeCode" placeholder="如 exit" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="planDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="planDialog.saving" @click="submitPlan">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { areaByLot } from '@/api/lot'
import { useLotOptions } from '@/composables/useLotOptions'
import {
  indoorAuto,
  indoorGraph,
  indoorGraphSave,
  indoorImport,
  indoorPlan,
  indoorPlanSave,
  indoorPublish,
  indoorValidate,
  uploadFile
} from '@/api/indoor'

const { lots } = useLotOptions()

const nodeTypes = [
  { value: 'CORRIDOR', label: '通道', color: '#909399' },
  { value: 'SPOT', label: '车位停靠点', color: '#e6a23c' },
  { value: 'ENTRANCE', label: '入口', color: '#67c23a' },
  { value: 'EXIT', label: '出口', color: '#f56c6c' },
  { value: 'ELEVATOR', label: '电梯', color: '#409eff' },
  { value: 'STAIRS', label: '楼梯', color: '#409eff' },
  { value: 'POI', label: 'POI', color: '#909399' }
]
const landmarkTypes = [
  { value: 'ELEVATOR', label: '电梯厅' },
  { value: 'STAIRS', label: '楼梯' },
  { value: 'PILLAR', label: '承重柱' },
  { value: 'ENTRANCE', label: '入口' },
  { value: 'EXIT', label: '出口' },
  { value: 'POI', label: '其他 POI' }
]

const selectedLotId = ref('')
const selectedAreaId = ref('')
const areas = ref([])
const graph = reactive({ nodes: [], edges: [], landmarks: [], spots: [] })
const plan = reactive({ imageUrl: '', planWidthPx: null, planHeightPx: null, metersPerPx: 0.05 })
const mode = ref('select')
const newNodeType = ref('CORRIDOR')
const landmarkType = ref('ELEVATOR')
const selectedNodeCode = ref('')
const connectFrom = ref('')
const saving = ref(false)
const issues = ref([])
const issuesDialog = reactive({ visible: false })
const importDialog = reactive({ visible: false, saving: false, csv: '' })
const planDialog = reactive({ visible: false, saving: false })
const planForm = reactive({ imageUrl: '', planWidthPx: null, planHeightPx: null, metersPerPx: 0.05, entryNodeCode: '', exitNodeCode: '' })

const canvasRef = ref()
const dragging = ref(null)
const dragMoved = ref(false)
const imageCache = ref(null)
const view = reactive({ width: 980, height: 620, pad: 30, scale: 10 })

const selectedNode = computed(() => graph.nodes.find((node) => node.nodeCode === selectedNodeCode.value))

const planWidthMeters = computed(() => {
  if (plan.planWidthPx && plan.metersPerPx) return plan.planWidthPx * plan.metersPerPx
  return Math.max(60, ...graph.spots.map((s) => Number(s.x || 0) + Number(s.width || 5) + 10), ...graph.nodes.map((n) => Number(n.x || 0) + 10))
})
const planHeightMeters = computed(() => {
  if (plan.planHeightPx && plan.metersPerPx) return plan.planHeightPx * plan.metersPerPx
  return Math.max(40, ...graph.spots.map((s) => Number(s.y || 0) + Number(s.height || 7) + 10), ...graph.nodes.map((n) => Number(n.y || 0) + 10))
})

function computeScale() {
  view.scale = Math.min(
    (view.width - view.pad * 2) / planWidthMeters.value,
    (view.height - view.pad * 2) / planHeightMeters.value
  )
}

function toPx(x, y) {
  return [view.pad + Number(x || 0) * view.scale, view.pad + Number(y || 0) * view.scale]
}

function toMeter(px, py) {
  return [
    Math.round(((px - view.pad) / view.scale) * 10) / 10,
    Math.round(((py - view.pad) / view.scale) * 10) / 10
  ]
}

async function loadAreas() {
  selectedAreaId.value = ''
  areas.value = selectedLotId.value ? (await areaByLot(selectedLotId.value)) || [] : []
  graph.nodes = []
  graph.edges = []
  graph.landmarks = []
  graph.spots = []
  draw()
}

async function loadGraph() {
  if (!selectedAreaId.value) return
  const areaId = selectedAreaId.value
  const [graphData, planData] = await Promise.all([indoorGraph(areaId), indoorPlan(areaId)])
  graph.nodes = graphData.nodes || []
  graph.edges = graphData.edges || []
  graph.landmarks = graphData.landmarks || []
  graph.spots = graphData.spots || []
  Object.assign(plan, {
    imageUrl: planData.imageUrl || '',
    planWidthPx: planData.planWidthPx || null,
    planHeightPx: planData.planHeightPx || null,
    metersPerPx: planData.metersPerPx ?? 0.05
  })
  selectedNodeCode.value = ''
  connectFrom.value = ''
  imageCache.value = null
  if (plan.imageUrl) {
    const image = new Image()
    image.onload = () => {
      imageCache.value = image
      draw()
    }
    image.src = plan.imageUrl
  }
  computeScale()
  draw()
}

function draw() {
  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  ctx.clearRect(0, 0, view.width, view.height)
  ctx.fillStyle = '#fafafa'
  ctx.fillRect(0, 0, view.width, view.height)

  const widthM = planWidthMeters.value
  const heightM = planHeightMeters.value
  const [left, top] = toPx(0, 0)
  const planW = widthM * view.scale
  const planH = heightM * view.scale

  if (imageCache.value) {
    ctx.globalAlpha = 0.55
    ctx.drawImage(imageCache.value, left, top, planW, planH)
    ctx.globalAlpha = 1
  }

  ctx.strokeStyle = '#e4e7ed'
  ctx.lineWidth = 0.5
  for (let x = 0; x <= widthM; x += 1) {
    const [px] = toPx(x, 0)
    ctx.beginPath()
    ctx.moveTo(px, top)
    ctx.lineTo(px, top + planH)
    ctx.stroke()
  }
  for (let y = 0; y <= heightM; y += 1) {
    const [, py] = toPx(0, y)
    ctx.beginPath()
    ctx.moveTo(left, py)
    ctx.lineTo(left + planW, py)
    ctx.stroke()
  }
  ctx.strokeStyle = '#c0c4cc'
  ctx.lineWidth = 1
  ctx.strokeRect(left, top, planW, planH)

  // 车位
  graph.spots.forEach((spot) => {
    const [x, y] = toPx(spot.x, spot.y)
    const w = Number(spot.width || 4.6) * view.scale
    const h = Number(spot.height || 7) * view.scale
    ctx.fillStyle = 'rgba(230, 162, 60, 0.18)'
    ctx.strokeStyle = '#e6a23c'
    ctx.lineWidth = 1
    ctx.fillRect(x, y, w, h)
    ctx.strokeRect(x, y, w, h)
    if (view.scale > 7) {
      ctx.fillStyle = '#8a5a00'
      ctx.font = '10px sans-serif'
      ctx.fillText(spot.code, x + 2, y + 12)
    }
  })

  // 设施
  graph.landmarks.forEach((landmark) => {
    const [x, y] = toPx(landmark.x, landmark.y)
    ctx.fillStyle = 'rgba(230, 162, 60, 0.5)'
    if (landmark.type === 'PILLAR') {
      const w = Number(landmark.width || 1.6) * view.scale
      const h = Number(landmark.height || 1.6) * view.scale
      ctx.fillRect(x, y, w, h)
      ctx.strokeStyle = '#b88230'
      ctx.strokeRect(x, y, w, h)
    } else {
      ctx.beginPath()
      ctx.arc(x, y, 6, 0, Math.PI * 2)
      ctx.fill()
    }
    ctx.fillStyle = '#606266'
    ctx.font = '10px sans-serif'
    if (landmark.label) ctx.fillText(landmark.label, x + 8, y - 6)
  })

  // 边
  const nodeByCode = Object.fromEntries(graph.nodes.map((node) => [node.nodeCode, node]))
  graph.edges.forEach((edge) => {
    const from = nodeByCode[edge.from]
    const to = nodeByCode[edge.to]
    if (!from || !to) return
    const [x1, y1] = toPx(from.x, from.y)
    const [x2, y2] = toPx(to.x, to.y)
    ctx.strokeStyle = 'rgba(64, 158, 255, 0.6)'
    ctx.lineWidth = 1.5
    ctx.beginPath()
    ctx.moveTo(x1, y1)
    ctx.lineTo(x2, y2)
    ctx.stroke()
    const angle = Math.atan2(y2 - y1, x2 - x1)
    ctx.fillStyle = 'rgba(64, 158, 255, 0.8)'
    ctx.beginPath()
    ctx.moveTo(x2, y2)
    ctx.lineTo(x2 - 6 * Math.cos(angle - 0.4), y2 - 6 * Math.sin(angle - 0.4))
    ctx.lineTo(x2 - 6 * Math.cos(angle + 0.4), y2 - 6 * Math.sin(angle + 0.4))
    ctx.closePath()
    ctx.fill()
  })

  // 节点
  graph.nodes.forEach((node) => {
    const [x, y] = toPx(node.x, node.y)
    const color = nodeTypes.find((type) => type.value === node.nodeType)?.color || '#909399'
    ctx.fillStyle = color
    ctx.beginPath()
    ctx.arc(x, y, node.nodeCode === selectedNodeCode.value ? 6 : 4, 0, Math.PI * 2)
    ctx.fill()
    if (node.nodeCode === selectedNodeCode.value || node.nodeCode === connectFrom.value) {
      ctx.strokeStyle = '#303133'
      ctx.lineWidth = 2
      ctx.beginPath()
      ctx.arc(x, y, 8, 0, Math.PI * 2)
      ctx.stroke()
    }
    if (view.scale > 6) {
      ctx.fillStyle = '#303133'
      ctx.font = '9px sans-serif'
      ctx.fillText(node.nodeCode, x + 6, y + 3)
    }
  })
}

function eventMeter(event) {
  const rect = canvasRef.value.getBoundingClientRect()
  const scaleX = canvasRef.value.width / rect.width
  const scaleY = canvasRef.value.height / rect.height
  const px = (event.clientX - rect.left) * scaleX
  const py = (event.clientY - rect.top) * scaleY
  return toMeter(px, py)
}

function hitNode(x, y) {
  return graph.nodes.find((node) => {
    const [px, py] = toPx(node.x, node.y)
    const [mx, my] = toPx(x, y)
    return Math.hypot(px - mx, py - my) <= 10
  })
}

function hitSpot(x, y) {
  return graph.spots.find((spot) => {
    const left = Number(spot.x || 0)
    const top = Number(spot.y || 0)
    return x >= left && x <= left + Number(spot.width || 4.6) && y >= top && y <= top + Number(spot.height || 7)
  })
}

function nextNodeCode(prefix) {
  let index = 1
  while (graph.nodes.some((node) => node.nodeCode === `${prefix}_${index}`)) index++
  return `${prefix}_${index}`
}

function addNode(type, x, y) {
  const node = {
    nodeCode: nextNodeCode(type === 'SPOT' ? 'P' : 'N'),
    nodeType: type,
    x,
    y,
    spaceNo: '',
    label: ''
  }
  graph.nodes.push(node)
  selectedNodeCode.value = node.nodeCode
  draw()
}

function addSpotNode(spot) {
  const code = `P_${spot.code}`
  if (graph.nodes.some((node) => node.nodeCode === code)) {
    ElMessage.warning(`车位 ${spot.code} 已有停靠节点`)
    return
  }
  graph.nodes.push({
    nodeCode: code,
    nodeType: 'SPOT',
    x: Number(spot.x || 0) + Number(spot.width || 4.6) / 2,
    y: Number(spot.y || 0) + Number(spot.height || 7) + 0.5,
    spaceNo: spot.code,
    label: ''
  })
  selectedNodeCode.value = code
  draw()
}

function addEdge(from, to) {
  if (!from || !to || from === to) return
  if (graph.edges.some((edge) => edge.from === from && edge.to === to)) return
  graph.edges.push({ from, to })
  draw()
}

function removeNode(code) {
  graph.nodes = graph.nodes.filter((node) => node.nodeCode !== code)
  graph.edges = graph.edges.filter((edge) => edge.from !== code && edge.to !== code)
  if (selectedNodeCode.value === code) selectedNodeCode.value = ''
  draw()
}

function addLandmark(x, y) {
  graph.landmarks.push({
    type: landmarkType.value,
    x,
    y,
    width: landmarkType.value === 'PILLAR' ? 1.6 : null,
    height: landmarkType.value === 'PILLAR' ? 1.6 : null,
    label: landmarkTypes.find((type) => type.value === landmarkType.value)?.label || ''
  })
  draw()
}

function onCanvasClick(event) {
  const [x, y] = eventMeter(event)
  const hit = hitNode(x, y)
  if (mode.value === 'select') {
    selectedNodeCode.value = hit?.nodeCode || ''
  } else if (mode.value === 'add') {
    addNode(newNodeType.value, x, y)
  } else if (mode.value === 'spot') {
    const spot = hitSpot(x, y)
    if (spot) addSpotNode(spot)
    else ElMessage.warning('请点击车位矩形添加停靠节点')
  } else if (mode.value === 'connect') {
    if (!hit) return
    if (!connectFrom.value) {
      connectFrom.value = hit.nodeCode
    } else {
      addEdge(connectFrom.value, hit.nodeCode)
      connectFrom.value = ''
    }
  } else if (mode.value === 'landmark') {
    addLandmark(x, y)
  } else if (mode.value === 'delete') {
    if (hit) removeNode(hit.nodeCode)
  }
  draw()
}

function onMouseDown(event) {
  const [x, y] = eventMeter(event)
  const hit = hitNode(x, y)
  if (hit) {
    dragging.value = hit.nodeCode
    dragMoved.value = false
  }
}

function onMouseMove(event) {
  if (!dragging.value) return
  const [x, y] = eventMeter(event)
  const node = graph.nodes.find((item) => item.nodeCode === dragging.value)
  if (!node) return
  node.x = Math.max(0, x)
  node.y = Math.max(0, y)
  dragMoved.value = true
  draw()
}

function onMouseUp() {
  dragging.value = null
}

async function saveGraph() {
  if (!selectedAreaId.value) return
  saving.value = true
  try {
    const payload = {
      areaId: selectedAreaId.value,
      nodes: graph.nodes.map((node) => ({
        nodeCode: node.nodeCode,
        nodeType: node.nodeType,
        x: Number(node.x),
        y: Number(node.y),
        spaceNo: node.spaceNo || null,
        label: node.label || null
      })),
      edges: graph.edges,
      landmarks: graph.landmarks
    }
    const saved = await indoorGraphSave(selectedAreaId.value, payload)
    graph.nodes = saved.nodes || []
    graph.edges = saved.edges || []
    graph.landmarks = saved.landmarks || []
    graph.spots = saved.spots || []
    ElMessage.success('路网已保存为草稿，发布校验通过后 App 才会生效')
    draw()
  } finally {
    saving.value = false
  }
}

async function validateGraph() {
  issues.value = (await indoorValidate(selectedAreaId.value)) || []
  issuesDialog.visible = true
}

async function publishGraph() {
  await saveGraph()
  await ElMessageBox.confirm('发布后 App 下次拉取配置即可使用新路网，确认发布？', '发布导航配置', {
    type: 'warning'
  })
  const result = (await indoorPublish(selectedAreaId.value)) || []
  issues.value = result
  ElMessage.success('发布成功')
  loadGraph()
}

async function autoGenerate() {
  await ElMessageBox.confirm(
    '将按车位坐标重新生成通道、停靠节点与单向边，并覆盖当前路网（车位与设施保留）。继续？',
    '按车位生成路网',
    { type: 'warning' }
  )
  const saved = await indoorAuto(selectedAreaId.value)
  graph.nodes = saved.nodes || []
  graph.edges = saved.edges || []
  graph.landmarks = saved.landmarks || []
  graph.spots = saved.spots || []
  ElMessage.success('已生成，请预检后发布')
  loadGraph()
}

async function submitImport() {
  importDialog.saving = true
  try {
    const result = await indoorImport(selectedAreaId.value, { csv: importDialog.csv })
    if (result.imported) {
      ElMessage.success(`导入成功：节点 ${result.nodeCount}，边 ${result.edgeCount}，设施 ${result.landmarkCount}`)
      importDialog.visible = false
      loadGraph()
    } else {
      ElMessage.error(`导入失败：${(result.errors || []).length} 行有误，请检查格式`)
    }
  } finally {
    importDialog.saving = false
  }
}

function openPlan() {
  Object.assign(planForm, {
    imageUrl: plan.imageUrl || '',
    planWidthPx: plan.planWidthPx,
    planHeightPx: plan.planHeightPx,
    metersPerPx: plan.metersPerPx || 0.05,
    entryNodeCode: graph.nodes.find((node) => node.nodeType === 'ENTRANCE')?.nodeCode || '',
    exitNodeCode: graph.nodes.find((node) => node.nodeType === 'EXIT')?.nodeCode || ''
  })
  planDialog.visible = true
}

function handlePlanUpload(file) {
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('平面图不能超过 2MB')
    return false
  }
  uploadFile(file).then((res) => {
    planForm.imageUrl = res.url
    const image = new Image()
    image.onload = () => {
      planForm.planWidthPx = image.naturalWidth
      planForm.planHeightPx = image.naturalHeight
    }
    image.src = res.url
  })
  return false
}

async function submitPlan() {
  planDialog.saving = true
  try {
    await indoorPlanSave(selectedAreaId.value, { ...planForm })
    ElMessage.success('平面图参数已保存')
    planDialog.visible = false
    loadGraph()
  } finally {
    planDialog.saving = false
  }
}

watch(
  () => graph.nodes.map((node) => `${node.nodeCode}:${node.x}:${node.y}`).join('|'),
  () => draw()
)

onMounted(async () => {
  await nextTick()
  draw()
})
</script>

<style scoped>
.editor-wrap {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.editor-canvas {
  flex: 1;
  overflow: auto;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 6px;
}
.editor-canvas canvas {
  display: block;
  max-width: 100%;
  cursor: crosshair;
}
.editor-side {
  width: 240px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.editor-side :deep(.el-radio-group) {
  display: grid;
}
.side-label {
  font-size: 12px;
  color: #909399;
  margin: 8px 0 4px;
}
.legend {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #606266;
}
.legend i {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}
</style>
