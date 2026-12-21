<template>
  <template v-if="visible">
    <el-sub-menu v-if="hasChildren" :index="subMenuIndex">
      <template #title>
        <el-icon v-if="iconName"><component :is="iconName" /></el-icon>
        <span>{{ item.menuName }}</span>
      </template>
      <SidebarItem v-for="child in children" :key="child.id" :item="child" />
    </el-sub-menu>
    <el-menu-item v-else :index="item.path">
      <el-icon v-if="iconName"><component :is="iconName" /></el-icon>
      <template #title>{{ item.menuName }}</template>
    </el-menu-item>
  </template>
</template>

<script setup>
import { computed } from 'vue'
import { resolveIcon } from '@/utils/icons'

defineOptions({ name: 'SidebarItem' })

const props = defineProps({
  item: { type: Object, required: true }
})

const visible = computed(() => props.item.visible === 0 && props.item.menuType !== 'F')

const children = computed(() =>
  (props.item.children || []).filter((child) => child.visible === 0 && child.menuType !== 'F')
)

const hasChildren = computed(() => children.value.length > 0)

const iconName = computed(() => resolveIcon(props.item.icon))

const subMenuIndex = computed(() => props.item.path || `menu-group-${props.item.id}`)
</script>
