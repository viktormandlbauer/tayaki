import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/stores/auth";

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/components/pages/HomeView.vue'),
  },

  {
    path: '/products',
    name: 'products',
    component: () => import('@/components/pages/product/ProductsView.vue'),
  },
  {
    path: '/products/:id',
    name: 'product-detail',
    component: () => import('@/components/pages/product/ProductDetailView.vue'),
  },
  {
    path: '/allergies',
    name: 'allergies',
    component: () => import('@/components/pages/info/AllergiesView.vue'),
  },
  {
    path: '/contact',
    name: 'contact',
    component: () => import('@/components/pages/info/ContactView.vue'),
  },
  {
    path: '/about',
    name: 'about',
    component: () => import('@/components/pages/info/AboutView.vue'),
  },
  {
    path: '/imprint',
    name: 'imprint',
    component: () => import('@/components/pages/info/ImprintView.vue'),
  },
  {
    path: '/help',
    name: 'help',
    component: () => import('@/components/pages/info/HelpView.vue'),
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('@/components/pages/user/ProfileView.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/profile/reviews',
    name: 'reviews',
    component: () => import('@/components/pages/user/ReviewsView.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/users',
    name: 'admin-users',
    component: () => import('@/components/pages/admin/UserManagementView.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
  },
  {
    path: '/admin/products',
    name: 'admin-products',
    component: () => import('@/components/pages/admin/ProductManagementView.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
  },
  {
    path: '/admin/flavours',
    name: 'admin-flavours',
    component: () => import('@/components/pages/admin/FlavourManagementView.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
  },
  {
    path: '/404',
    name: 'not-found',
    component: () => import('@/components/pages/NotFoundView.vue'),
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore();

  const isAuthenticated = authStore.isAuthed;
  const isAdmin = authStore.isAdmin;

  if (to.meta.requiresAdmin && !isAdmin) {
    next({ name: 'not-found' });
  }
  else if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: 'home' });
  }
  else {
    next();
  }
});

export default router;
