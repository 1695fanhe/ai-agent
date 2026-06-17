import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import ManusView from '@/views/ManusView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', name: 'home', component: HomeView, meta: { title: 'AI智能体' } },
    {
      path: '/manus',
      name: 'manus',
      component: ManusView,
      meta: { title: 'AI 超级智能体' },
    },
  ],
})

router.afterEach((to) => {
  document.title = to.meta.title || 'AI智能体'
})

export default router
