<template>
  <div style="max-width:960px;margin:24px auto;padding:16px;font-family:system-ui,Arial">
    <h1>高校分类</h1>
    <div style="margin-bottom: 16px;">
      <select v-model="selectedProvince" style="padding: 8px; border-radius: 4px; border: 1px solid #ccc;">
        <option value="">全部省份</option>
        <option v-for="p in provinces" :key="p" :value="p">{{ p }}</option>
      </select>
    </div>
    <div class="panel">
      <div class="panel-header" @click="toggle('985')">
        <span>985高校</span>
        <span>{{ open985 ? '收起' : '展开' }}</span>
      </div>
      <div v-if="open985" class="panel-body">
        <div v-if="loading" class="loading">加载中...</div>
        <ul v-else class="list">
          <li v-for="u in universities985" :key="u.id" class="uni">
            <div class="uni-row">
              <router-link :to="`/university/${u.id}`">
                {{ u.name }}
                <span v-if="u.type" style="font-size: 0.85em; color: #666; margin-left: 8px;">({{ u.type }})</span>
              </router-link>
            </div>
          </li>
        </ul>
      </div>
    </div>
    <div class="panel">
      <div class="panel-header" @click="toggle('211')">
        <span>211高校</span>
        <span>{{ open211 ? '收起' : '展开' }}</span>
      </div>
      <div v-if="open211" class="panel-body">
        <div v-if="loading" class="loading">加载中...</div>
        <ul v-else class="list">
          <li v-for="u in universities211" :key="u.id" class="uni">
            <div class="uni-row">
              <router-link :to="`/university/${u.id}`">
                {{ u.name }}
                <span v-if="u.type" style="font-size: 0.85em; color: #666; margin-left: 8px;">({{ u.type }})</span>
              </router-link>
            </div>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '../api'
const open985 = ref(true)
const open211 = ref(true)
const loading = ref(false)
const allUniversities = ref([])
const selectedProvince = ref('')

const provinces = computed(() => {
  const p = new Set(allUniversities.value.map(u => u.province).filter(Boolean))
  return Array.from(p).sort()
})

const filteredUniversities = computed(() => {
  if (!selectedProvince.value) return allUniversities.value
  return allUniversities.value.filter(u => u.province === selectedProvince.value)
})

const universities985 = computed(() => filteredUniversities.value.filter(u => u.is985))
const universities211 = computed(() => filteredUniversities.value.filter(u => u.is211 && !u.is985))

onMounted(async () => {
  loading.value = true
  const res = await api.get('/api/universities')
  allUniversities.value = res.data || []
  loading.value = false
})
function toggle(kind) {
  if (kind === '985') open985.value = !open985.value
  if (kind === '211') open211.value = !open211.value
}
</script>

<style>
.panel{border:1px solid #e5e5e5;border-radius:8px;margin:12px 0;overflow:hidden}
.panel-header{display:flex;justify-content:space-between;align-items:center;padding:12px 16px;background:#f7f7f9;cursor:pointer;font-weight:600}
.panel-body{padding:8px 0}
.list{list-style:none;padding:0;margin:0}
.uni{border-top:1px solid #f0f0f0}
.uni:first-child{border-top:none}
.uni-row{display:flex;justify-content:space-between;align-items:center;padding:10px 16px}
.uni-row a{text-decoration:none;color:#2c7be5}
.uni-row a:hover{text-decoration:underline}
.loading{padding:12px 16px;color:#888}
</style>
