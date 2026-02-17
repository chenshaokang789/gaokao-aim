<template>
  <div class="college-page">
    <div class="header" v-if="college">
      <h1>{{ college.name }}</h1>
      <p>招生专业及录取分数线</p>
    </div>
    <div v-else-if="loading">
      <h1>加载中...</h1>
    </div>
    <div v-else>
      <h1>未找到学院信息</h1>
    </div>

    <div class="filters">
      <div class="filter-item">
        <label>省份:</label>
        <select v-model="selectedProvince">
          <option value="">全部</option>
          <option v-for="p in provinces" :key="p" :value="p">{{ p }}</option>
        </select>
      </div>
      <div class="filter-item">
        <label>年份:</label>
        <select v-model="selectedYear">
          <option value="">全部</option>
          <option v-for="y in years" :key="y" :value="y">{{ y }}</option>
        </select>
      </div>
    </div>

    <div class="data-table">
      <table>
        <thead>
          <tr>
            <th>专业名称</th>
            <th>省份</th>
            <th>年份</th>
            <th>批次</th>
            <th>最低分</th>
            <th>最低位次</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in filteredCutoffs" :key="item.id">
            <td>{{ getMajorName(item.collegeMajorId) }}</td>
            <td>{{ item.province }}</td>
            <td>{{ item.year }}</td>
            <td>{{ item.batch }}</td>
            <td>{{ item.minScore }}</td>
            <td>{{ item.minRank }}</td>
          </tr>
          <tr v-if="filteredCutoffs.length === 0">
            <td colspan="6" style="text-align: center; color: #666;">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  props: ['uniId', 'collegeId'],
  data() {
    return {
      college: null,
      majors: [],
      cutoffs: [],
      loading: true,
      selectedProvince: '',
      selectedYear: '',
      majorMap: {}
    }
  },
  computed: {
    provinces() {
      const s = new Set(this.cutoffs.map(c => c.province))
      return Array.from(s).sort()
    },
    years() {
      const s = new Set(this.cutoffs.map(c => c.year))
      return Array.from(s).sort((a, b) => b - a)
    },
    filteredCutoffs() {
      return this.cutoffs.filter(c => {
        if (this.selectedProvince && c.province !== this.selectedProvince) return false
        if (this.selectedYear && c.year !== parseInt(this.selectedYear)) return false
        return true
      })
    }
  },
  mounted() {
    this.fetchAllData()
  },
  methods: {
    async fetchAllData() {
      this.loading = true
      try {
        // 1. Fetch College Info
        const collegesRes = await api.get(`/api/universities/${this.uniId}/colleges`)
        this.college = collegesRes.data.find(c => c.id == this.collegeId)

        // 2. Fetch Majors
        const majorsRes = await api.get(`/api/colleges/${this.collegeId}/majors`)
        this.majors = majorsRes.data
        this.majors.forEach(m => {
          this.majorMap[m.id] = m.nameLocal
        })

        // 3. Fetch Cutoffs
        const cutoffsRes = await api.get(`/api/cutoffs?collegeId=${this.collegeId}`)
        this.cutoffs = cutoffsRes.data

      } catch (err) {
        console.error("Error fetching data:", err)
      } finally {
        this.loading = false
      }
    },
    getMajorName(id) {
      return this.majorMap[id] || `未知专业(${id})`
    }
  }
}
</script>

<style scoped>
.college-page {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}
.header {
  margin-bottom: 20px;
  border-bottom: 2px solid #eee;
  padding-bottom: 10px;
}
.filters {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  background: #f9f9f9;
  padding: 15px;
  border-radius: 8px;
}
.filter-item {
  display: flex;
  align-items: center;
  gap: 10px;
}
select {
  padding: 5px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}
.data-table table {
  width: 100%;
  border-collapse: collapse;
}
.data-table th, .data-table td {
  border: 1px solid #eee;
  padding: 12px;
  text-align: left;
}
.data-table th {
  background-color: #f5f5f5;
  font-weight: bold;
}
.data-table tr:hover {
  background-color: #fdfdfd;
}
</style>
