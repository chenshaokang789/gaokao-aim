import { createRouter, createWebHistory } from 'vue-router'
import Home from './pages/Home.vue'
import University from './pages/University.vue'
import College from './pages/College.vue'
import Admin from './pages/Admin.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/university/:id', component: University, props: true },
  { path: '/university/:uniId/college/:collegeId', component: College, props: true },
  { path: '/admin', component: Admin },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
