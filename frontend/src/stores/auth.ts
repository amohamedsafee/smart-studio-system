import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import api from '@/core/api/axios';
import type { Role } from '@/core/constants/studio';

export interface AuthUser {
  accountId: number;
  fullName: string;
  email: string;
  role: Role;
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('studio_token'));
  const savedUser = localStorage.getItem('studio_user');
  const user = ref<AuthUser | null>(savedUser ? JSON.parse(savedUser) : null);

  const isAuthenticated = computed(() => Boolean(token.value && user.value));
  const isStaff = computed(() => Boolean(user.value && user.value.role !== 'CLIENT'));
  const isAdmin = computed(() => user.value?.role === 'ADMIN');

  function setSession(newToken: string, newUser: AuthUser) {
    token.value = newToken;
    user.value = newUser;
    localStorage.setItem('studio_token', newToken);
    localStorage.setItem('studio_user', JSON.stringify(newUser));
  }

  async function login(email: string, password: string) {
    const { data } = await api.post('/auth/login', { email, password });
    setSession(data.token, {
      accountId: data.accountId,
      fullName: data.fullName,
      email: data.email,
      role: data.role,
    });
    return data as AuthUser;
  }

  async function register(payload: { fullName: string; email: string; phone?: string; password: string }) {
    const { data } = await api.post('/auth/register', payload);
    setSession(data.token, {
      accountId: data.accountId,
      fullName: data.fullName,
      email: data.email,
      role: data.role,
    });
    return data as AuthUser;
  }

  async function logout() {
    try {
      if (token.value) {
        await api.post('/auth/logout');
      }
    } catch {
      // Ignore network errors on logout
    } finally {
      token.value = null;
      user.value = null;
      localStorage.removeItem('studio_token');
      localStorage.removeItem('studio_user');
    }
  }

  return { token, user, isAuthenticated, isStaff, isAdmin, setSession, login, register, logout };
});
