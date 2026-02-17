<template>
  <div class="admin-page">
    <div class="header">
      <h1>后台管理系统</h1>
      <router-link to="/">返回首页</router-link>
    </div>

    <div class="tabs">
      <button 
        v-for="tab in tabs" 
        :key="tab.key"
        :class="{ active: currentTab === tab.key }"
        @click="currentTab = tab.key"
      >
        {{ tab.label }}
      </button>
    </div>

    <div class="content">
      
      <!-- ==================== University Tab ==================== -->
      <div v-if="currentTab === 'university'" class="tab-content">
        <!-- Import Section -->
        <div class="card mb-4">
          <h3>批量导入高校</h3>
          <p class="hint">CSV 表头：学校名称, 省份, 城市, 985, 211, 双一流, 类型</p>
          <div class="upload-area">
            <input type="file" ref="uniFile" accept=".csv" />
            <button @click="uploadCsv('uni')" :disabled="loading.upload">
              {{ loading.upload ? '上传中...' : '上传并导入' }}
            </button>
          </div>
        </div>

        <!-- CRUD Section -->
        <div class="card">
          <div class="card-header">
            <h3>高校列表</h3>
            <div class="actions">
              <input v-model="search.uni" placeholder="搜索学校名称/城市..." @keyup.enter="fetchUniversities" />
              <button @click="fetchUniversities">搜索</button>
              <button class="btn-primary" @click="openUniModal()">新增高校</button>
            </div>
          </div>
          
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>名称</th>
                <th>省份/城市</th>
                <th>标签</th>
                <th>类型</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="u in list.uni" :key="u.id">
                <td>{{ u.id }}</td>
                <td>{{ u.name }}</td>
                <td>{{ u.province }} - {{ u.city }}</td>
                <td>
                  <span v-if="u.is985" class="tag">985</span>
                  <span v-if="u.is211" class="tag">211</span>
                  <span v-if="u.doubleFirstClass" class="tag">双一流</span>
                </td>
                <td>{{ u.type }}</td>
                <td>
                  <button class="btn-sm" @click="openUniModal(u)">编辑</button>
                  <button class="btn-sm btn-danger" @click="deleteItem('universities', u.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ==================== College Tab ==================== -->
      <div v-if="currentTab === 'college'" class="tab-content">
        <div class="card mb-4">
          <h3>批量导入学院</h3>
          <p class="hint">CSV 表头：学校名称, 学院名称, 别名</p>
          <div class="upload-area">
            <input type="file" ref="collegeFile" accept=".csv" />
            <button @click="uploadCsv('college')" :disabled="loading.upload">
              {{ loading.upload ? '上传中...' : '上传并导入' }}
            </button>
          </div>
        </div>

        <div class="card">
          <div class="card-header">
            <h3>学院列表</h3>
            <div class="actions">
              <input v-model="search.college" placeholder="搜索学院/学校..." @keyup.enter="fetchColleges" />
              <button @click="fetchColleges">搜索</button>
              <button class="btn-primary" @click="openCollegeModal()">新增学院</button>
            </div>
          </div>
          
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>所属高校</th>
                <th>学院名称</th>
                <th>别名</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in list.college" :key="c.id">
                <td>{{ c.id }}</td>
                <td>{{ c.universityName }}</td>
                <td>{{ c.name }}</td>
                <td>{{ c.alias }}</td>
                <td>
                  <button class="btn-sm" @click="openCollegeModal(c)">编辑</button>
                  <button class="btn-sm btn-danger" @click="deleteItem('colleges', c.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ==================== Cutoff Tab ==================== -->
      <div v-if="currentTab === 'cutoff'" class="tab-content">
        <div class="card mb-4">
          <h3>批量导入分数线</h3>
          <p class="hint">CSV 表头：学校名称, 学院名称, 专业名称, 省份, 年份, 选科, 批次, 最低分, 最低位次</p>
          <div class="upload-area">
            <input type="file" ref="cutoffFile" accept=".csv" />
            <button @click="uploadCsv('cutoff')" :disabled="loading.upload">
              {{ loading.upload ? '上传中...' : '上传并导入' }}
            </button>
          </div>
        </div>

        <div class="card">
          <div class="card-header">
            <h3>分数线列表</h3>
            <div class="actions">
              <input v-model="search.cutoff" placeholder="搜索..." @keyup.enter="fetchCutoffs" />
              <button @click="fetchCutoffs">搜索</button>
              <!-- Manual Add for Cutoff is complex, maybe just Edit/Delete for now as per "manual modification" request, but I'll add button -->
              <!-- <button class="btn-primary" @click="openCutoffModal()">新增分数线</button> -->
            </div>
          </div>
          
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>高校</th>
                <th>学院</th>
                <th>专业</th>
                <th>省份/年份</th>
                <th>分数/位次</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in list.cutoff" :key="c.id">
                <td>{{ c.id }}</td>
                <td>{{ c.universityName }}</td>
                <td>{{ c.collegeName }}</td>
                <td>{{ c.majorName }}</td>
                <td>{{ c.province }} / {{ c.year }}</td>
                <td>{{ c.minScore }} / {{ c.minRank }}</td>
                <td>
                  <button class="btn-sm" @click="openCutoffModal(c)">编辑</button>
                  <button class="btn-sm btn-danger" @click="deleteItem('cutoffs', c.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

    </div>

    <!-- ==================== Modals ==================== -->
    
    <!-- University Modal -->
    <div v-if="modal.uni" class="modal-overlay">
      <div class="modal">
        <h3>{{ forms.uni.id ? '编辑高校' : '新增高校' }}</h3>
        <form @submit.prevent="saveUni">
          <div class="form-group">
            <label>名称</label>
            <input v-model="forms.uni.name" required />
          </div>
          <div class="form-row">
            <div class="form-group"><label>省份</label><input v-model="forms.uni.province" /></div>
            <div class="form-group"><label>城市</label><input v-model="forms.uni.city" /></div>
          </div>
          <div class="form-row">
            <label><input type="checkbox" v-model="forms.uni.is985"> 985</label>
            <label><input type="checkbox" v-model="forms.uni.is211"> 211</label>
            <label><input type="checkbox" v-model="forms.uni.doubleFirstClass"> 双一流</label>
          </div>
          <div class="form-group">
            <label>类型</label>
            <input v-model="forms.uni.type" />
          </div>
          <div class="modal-actions">
            <button type="button" @click="modal.uni = false">取消</button>
            <button type="submit" class="btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- College Modal -->
    <div v-if="modal.college" class="modal-overlay">
      <div class="modal">
        <h3>{{ forms.college.id ? '编辑学院' : '新增学院' }}</h3>
        <form @submit.prevent="saveCollege">
          <div class="form-group">
            <label>所属高校 ID</label>
            <input type="number" v-model="forms.college.universityId" required placeholder="请输入高校ID" />
            <small>请在高校列表中查找ID</small>
          </div>
          <div class="form-group">
            <label>学院名称</label>
            <input v-model="forms.college.name" required />
          </div>
          <div class="form-group">
            <label>别名</label>
            <input v-model="forms.college.alias" />
          </div>
          <div class="modal-actions">
            <button type="button" @click="modal.college = false">取消</button>
            <button type="submit" class="btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Cutoff Modal -->
    <div v-if="modal.cutoff" class="modal-overlay">
      <div class="modal">
        <h3>编辑分数线</h3>
        <form @submit.prevent="saveCutoff">
          <!-- Read-only info -->
          <div class="info-group">
            <p><strong>高校:</strong> {{ forms.cutoff.universityName }}</p>
            <p><strong>学院:</strong> {{ forms.cutoff.collegeName }}</p>
            <p><strong>专业:</strong> {{ forms.cutoff.majorName }}</p>
          </div>
          
          <div class="form-row">
            <div class="form-group"><label>年份</label><input type="number" v-model="forms.cutoff.year" /></div>
            <div class="form-group"><label>省份</label><input v-model="forms.cutoff.province" /></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label>分数</label><input type="number" v-model="forms.cutoff.minScore" /></div>
            <div class="form-group"><label>位次</label><input type="number" v-model="forms.cutoff.minRank" /></div>
          </div>
          <div class="form-row">
             <div class="form-group"><label>批次</label><input v-model="forms.cutoff.batch" /></div>
             <div class="form-group"><label>选科</label><input v-model="forms.cutoff.subjectTrack" /></div>
          </div>

          <div class="modal-actions">
            <button type="button" @click="modal.cutoff = false">取消</button>
            <button type="submit" class="btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Global Message -->
    <div v-if="message" :class="['global-message', message.type]">{{ message.text }}</div>

  </div>
</template>

<script>
import api from '../api'

export default {
  data() {
    return {
      currentTab: 'university',
      tabs: [
        { key: 'university', label: '高校管理' },
        { key: 'college', label: '学院管理' },
        { key: 'cutoff', label: '分数线管理' }
      ],
      loading: { upload: false },
      list: {
        uni: [],
        college: [],
        cutoff: []
      },
      search: {
        uni: '',
        college: '',
        cutoff: ''
      },
      modal: {
        uni: false,
        college: false,
        cutoff: false
      },
      forms: {
        uni: {},
        college: {},
        cutoff: {}
      },
      message: null
    }
  },
  mounted() {
    this.fetchUniversities()
  },
  watch: {
    currentTab(newVal) {
      if (newVal === 'university') this.fetchUniversities()
      else if (newVal === 'college') this.fetchColleges()
      else if (newVal === 'cutoff') this.fetchCutoffs()
    }
  },
  methods: {
    showMsg(text, type = 'success') {
      this.message = { text, type }
      setTimeout(() => this.message = null, 3000)
    },
    
    // --- University ---
    async fetchUniversities() {
      try {
        const res = await api.get('/api/admin/universities', { params: { keyword: this.search.uni } })
        this.list.uni = res.data
      } catch (e) { console.error(e) }
    },
    openUniModal(u = null) {
      this.forms.uni = u ? { ...u } : { is985: false, is211: false, doubleFirstClass: false }
      this.modal.uni = true
    },
    async saveUni() {
      try {
        const u = this.forms.uni
        if (u.id) {
          await api.put(`/api/admin/universities/${u.id}`, u)
          this.showMsg('更新成功')
        } else {
          await api.post('/api/admin/universities', u)
          this.showMsg('创建成功')
        }
        this.modal.uni = false
        this.fetchUniversities()
      } catch (e) {
        this.showMsg('保存失败: ' + (e.response?.data || e.message), 'error')
      }
    },

    // --- College ---
    async fetchColleges() {
      try {
        const res = await api.get('/api/admin/colleges', { params: { keyword: this.search.college } })
        this.list.college = res.data
      } catch (e) { console.error(e) }
    },
    openCollegeModal(c = null) {
      this.forms.college = c ? { ...c } : { universityId: '', name: '', alias: '' }
      this.modal.college = true
    },
    async saveCollege() {
      try {
        const c = this.forms.college
        if (c.id) {
          await api.put(`/api/admin/colleges/${c.id}`, c)
          this.showMsg('更新成功')
        } else {
          await api.post('/api/admin/colleges', c)
          this.showMsg('创建成功')
        }
        this.modal.college = false
        this.fetchColleges()
      } catch (e) {
        this.showMsg('保存失败', 'error')
      }
    },

    // --- Cutoff ---
    async fetchCutoffs() {
      try {
        const res = await api.get('/api/admin/cutoffs', { params: { keyword: this.search.cutoff } })
        this.list.cutoff = res.data
      } catch (e) { console.error(e) }
    },
    openCutoffModal(c) {
      this.forms.cutoff = { ...c }
      this.modal.cutoff = true
    },
    async saveCutoff() {
      try {
        const c = this.forms.cutoff
        await api.put(`/api/admin/cutoffs/${c.id}`, c)
        this.showMsg('更新成功')
        this.modal.cutoff = false
        this.fetchCutoffs()
      } catch (e) {
        this.showMsg('保存失败', 'error')
      }
    },

    // --- Common ---
    async deleteItem(type, id) {
      if (!confirm('确定删除吗？')) return
      try {
        await api.delete(`/api/admin/${type}/${id}`)
        this.showMsg('删除成功')
        if (type === 'universities') this.fetchUniversities()
        if (type === 'colleges') this.fetchColleges()
        if (type === 'cutoffs') this.fetchCutoffs()
      } catch (e) {
        this.showMsg('删除失败', 'error')
      }
    },

    async uploadCsv(type) {
      const fileInput = this.$refs[type + 'File']
      if (!fileInput || !fileInput.files[0]) return
      
      this.loading.upload = true
      const formData = new FormData()
      formData.append('file', fileInput.files[0])
      
      let endpoint = ''
      if (type === 'uni') endpoint = '/api/admin/universities/import/csv'
      else if (type === 'college') endpoint = '/api/admin/colleges/import/csv'
      else if (type === 'cutoff') endpoint = '/api/admin/cutoffs/import/csv'

      try {
        const res = await api.post(endpoint, formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        })
        this.showMsg(res.data)
        fileInput.value = ''
        // Refresh list
        if (type === 'uni') this.fetchUniversities()
        else if (type === 'college') this.fetchColleges()
        else if (type === 'cutoff') this.fetchCutoffs()
      } catch (e) {
        this.showMsg('上传失败: ' + (e.response?.data || e.message), 'error')
      } finally {
        this.loading.upload = false
      }
    }
  }
}
</script>

<style scoped>
.admin-page { max-width: 1000px; margin: 0 auto; padding: 20px; font-family: sans-serif; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 10px; }
.tabs { display: flex; gap: 10px; margin-bottom: 20px; }
.tabs button { padding: 10px 20px; background: #eee; border: none; border-radius: 4px; cursor: pointer; }
.tabs button.active { background: #007bff; color: white; }
.card { background: white; border: 1px solid #ddd; border-radius: 8px; padding: 20px; margin-bottom: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; }
.actions { display: flex; gap: 10px; }
.actions input { padding: 5px; border: 1px solid #ddd; border-radius: 4px; }
.upload-area { display: flex; gap: 10px; margin-top: 10px; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th, .data-table td { padding: 10px; border-bottom: 1px solid #eee; text-align: left; }
.data-table th { background: #f9f9f9; }
.tag { font-size: 0.8em; background: #eef; padding: 2px 5px; border-radius: 3px; margin-right: 5px; color: #666; }
.btn-primary { background: #007bff; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; }
.btn-danger { background: #dc3545; color: white; border: none; padding: 5px 10px; border-radius: 4px; cursor: pointer; margin-left: 5px; }
.btn-sm { padding: 3px 8px; font-size: 0.9em; border: 1px solid #ddd; background: white; cursor: pointer; border-radius: 3px; }
.mb-4 { margin-bottom: 20px; }
.modal-overlay { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center; z-index: 100; }
.modal { background: white; padding: 20px; border-radius: 8px; width: 500px; max-width: 90%; }
.form-group { margin-bottom: 15px; }
.form-row { display: flex; gap: 15px; margin-bottom: 15px; }
.form-row .form-group { flex: 1; margin-bottom: 0; }
.form-group label { display: block; margin-bottom: 5px; font-weight: bold; }
.form-group input { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
.global-message { position: fixed; top: 20px; right: 20px; padding: 10px 20px; border-radius: 4px; color: white; z-index: 1000; }
.global-message.success { background: #28a745; }
.global-message.error { background: #dc3545; }
</style>
