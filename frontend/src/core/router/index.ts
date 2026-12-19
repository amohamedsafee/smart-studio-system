import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import type { Role } from '@/core/constants/studio';
import ClientLayout from '@/components/layout/ClientLayout.vue';
import StaffLayout from '@/components/layout/StaffLayout.vue';
import LoginPage from '@/pages/auth/LoginPage.vue';
import RegisterPage from '@/pages/auth/RegisterPage.vue';
import ClientDashboard from '@/pages/client/ClientDashboard.vue';
import ClientEnquiries from '@/pages/client/ClientEnquiries.vue';
import NewEnquiry from '@/pages/client/NewEnquiry.vue';
import ClientBookings from '@/pages/client/ClientBookings.vue';
import ClientGallery from '@/pages/client/ClientGallery.vue';
import ClientProfilePage from '@/pages/client/ClientProfilePage.vue';
import BookingDetailPage from '@/pages/bookings/BookingDetailPage.vue';
import StaffEnquiries from '@/pages/staff/StaffEnquiries.vue';
import StaffBookings from '@/pages/staff/StaffBookings.vue';
import MyTasks from '@/pages/staff/MyTasks.vue';
import EquipmentRegister from '@/pages/staff/EquipmentRegister.vue';
import StaffDirectoryPage from '@/pages/staff/StaffDirectoryPage.vue';
import AdminReports from '@/pages/admin/AdminReports.vue';
import AdminUsersPage from '@/pages/admin/AdminUsersPage.vue';

const STAFF_ROLES: Role[] = ['ADMIN', 'RECEPTIONIST', 'PHOTOGRAPHER', 'VIDEOGRAPHER', 'EDITOR', 'ACCOUNTANT'];

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', component: LoginPage, meta: { public: true } },
    { path: '/register', component: RegisterPage, meta: { public: true } },
    {
      path: '/client',
      component: ClientLayout,
      meta: { allowedRoles: ['CLIENT'] as Role[] },
      children: [
        { path: 'dashboard', component: ClientDashboard },
        { path: 'enquiries', component: ClientEnquiries },
        { path: 'enquiries/new', component: NewEnquiry },
        { path: 'bookings', component: ClientBookings },
        { path: 'bookings/:id', component: BookingDetailPage },
        { path: 'gallery/:bookingId', component: ClientGallery },
        { path: 'profile', component: ClientProfilePage },
      ],
    },
    {
      path: '/staff',
      component: StaffLayout,
      meta: { allowedRoles: STAFF_ROLES },
      children: [
        { path: 'enquiries', component: StaffEnquiries },
        { path: 'bookings', component: StaffBookings },
        { path: 'bookings/:id', component: BookingDetailPage },
        { path: 'my-tasks', component: MyTasks },
        { path: 'equipment', component: EquipmentRegister },
        { path: 'directory', component: StaffDirectoryPage },
      ],
    },
    {
      path: '/admin',
      component: StaffLayout,
      meta: { allowedRoles: ['ADMIN'] as Role[] },
      children: [
        { path: 'reports', component: AdminReports },
        { path: 'users', component: AdminUsersPage },
      ],
    },
  ],
});

router.beforeEach((to) => {
  const auth = useAuthStore();

  if (to.meta.public) {
    if (auth.isAuthenticated && auth.user) {
      return auth.user.role === 'CLIENT' ? '/client/dashboard' : '/staff/enquiries';
    }
    return true;
  }

  if (!auth.isAuthenticated || !auth.user) {
    return '/login';
  }

  const allowedRoles = to.matched.find((r) => r.meta.allowedRoles)?.meta.allowedRoles as Role[] | undefined;
  if (allowedRoles && !allowedRoles.includes(auth.user.role)) {
    return auth.user.role === 'CLIENT' ? '/client/dashboard' : '/staff/enquiries';
  }
  return true;
});

export default router;
