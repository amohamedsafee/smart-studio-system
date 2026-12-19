import { createRouter, createWebHistory } from 'vue-router';
import ClientLayout from '@/components/layout/ClientLayout.vue';
import StaffLayout from '@/components/layout/StaffLayout.vue';
import ClientDashboard from '@/pages/client/ClientDashboard.vue';
import NewEnquiry from '@/pages/client/NewEnquiry.vue';
import ClientBookings from '@/pages/client/ClientBookings.vue';
import ClientGallery from '@/pages/client/ClientGallery.vue';
import StaffEnquiries from '@/pages/staff/StaffEnquiries.vue';
import StaffBookings from '@/pages/staff/StaffBookings.vue';
import MyTasks from '@/pages/staff/MyTasks.vue';
import EquipmentRegister from '@/pages/staff/EquipmentRegister.vue';
import AdminReports from '@/pages/admin/AdminReports.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/client/dashboard' },
    {
      path: '/client',
      component: ClientLayout,
      children: [
        { path: 'dashboard', component: ClientDashboard },
        { path: 'enquiries/new', component: NewEnquiry },
        { path: 'bookings', component: ClientBookings },
        { path: 'gallery/:bookingId', component: ClientGallery },
      ],
    },
    {
      path: '/staff',
      component: StaffLayout,
      children: [
        { path: 'enquiries', component: StaffEnquiries },
        { path: 'bookings', component: StaffBookings },
        { path: 'my-tasks', component: MyTasks },
        { path: 'equipment', component: EquipmentRegister },
      ],
    },
    {
      path: '/admin',
      component: StaffLayout,
      children: [{ path: 'reports', component: AdminReports }],
    },
  ],
});

export default router;
