import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/', redirect: '/items' },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/register', component: () => import('../views/Register.vue') },
  { path: '/items', component: () => import('../views/Items.vue'), meta: { public: true } },
  { path: '/mine', component: () => import('../views/Mine.vue'), meta: { requiresAuth: true } },
  { path: '/admin', component: () => import('../views/Admin.vue'), meta: { requiresAuth: true, requiresAdmin: true } }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (to.meta.requiresAuth && !store.isLogin) {
    next('/login')
  } else if (to.meta.requiresAdmin && !store.isAdmin) {
    next('/items')
  } else {
    next()
  }
})

export default router
