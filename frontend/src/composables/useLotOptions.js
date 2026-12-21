import { ref } from 'vue'
import { lotAll } from '@/api/lot'

const lots = ref([])
let loading = null

/** 停车场下拉选项，全局只请求一次 */
export function useLotOptions() {
  if (!loading) {
    loading = lotAll()
      .then((data) => {
        lots.value = data || []
      })
      .catch(() => {
        loading = null
      })
  }
  function lotName(lotId) {
    return lots.value.find((item) => item.id === lotId)?.lotName || '-'
  }
  return { lots, lotName }
}
