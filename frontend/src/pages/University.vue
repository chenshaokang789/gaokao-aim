<template>
  <div style="max-width:960px;margin:24px auto;padding:16px;font-family:system-ui,Arial">
    <div><router-link to="/">← 返回</router-link></div>
    <h1 style="margin:12px 0">{{ uniName || `学校 #${id}` }}</h1>
    <div v-if="loading" class="loading">加载院系中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="colleges.length === 0" class="empty">暂无院系信息</div>
    <ul v-else class="list">
      <li v-for="c in colleges" :key="c.id" class="row">
        <div>
          <router-link :to="`/university/${id}/college/${c.id}`" style="text-decoration: none; color: inherit; display: block; width: 100%;">
            {{ c.name }}<span v-if="c.alias">（{{ c.alias }}）</span>
            <span style="float: right; color: #666;">&gt;</span>
          </router-link>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api'
const route = useRoute()
const id = route.params.id
const loading = ref(false)
const error = ref('')
const colleges = ref([])
const uniName = ref('')
onMounted(async () => {
  loading.value = true
  error.value = ''
  try {
    const [colRes, uniRes] = await Promise.all([
      api.get(`/api/universities/${id}/colleges`),
      api.get('/api/universities'),
    ])
    colleges.value = colRes.data || []
    const all = uniRes.data || []
    const u = all.find(x => String(x.id) === String(id))
    uniName.value = u?.name || ''
  } catch (e) {
    console.error(e)
    error.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
})
</script>

<style>
.loading{padding:12px 16px;color:#888}
.error{padding:12px 16px;color:red}
.empty{padding:12px 16px;color:#666;font-style:italic}
.list{list-style:none;padding:0;margin:0}
.row{border-top:1px solid #f0f0f0;padding:10px 0}
.row:first-child{border-top:none}
</style>
