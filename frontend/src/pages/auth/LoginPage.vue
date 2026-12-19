<script setup lang="ts">
import { ref } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const auth = useAuthStore();
const router = useRouter();

const email = ref('');
const password = ref('');
const errorMsg = ref('');
const loading = ref(false);

async function handleLogin() {
  errorMsg.value = '';
  loading.value = true;
  try {
    const user = await auth.login(email.value, password.value);
    router.push(user.role === 'CLIENT' ? '/client/dashboard' : '/staff/enquiries');
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Unable to sign in. Check credentials or backend server.';
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="flex min-h-screen items-center justify-center bg-studio-ivory px-4 py-12">
    <div class="w-full max-w-md space-y-6">
      <div class="text-center">
        <img src="/studio99-logo.png" alt="STUDIO 99" class="mx-auto h-32 w-auto object-contain" />
        <h1 class="mt-4 text-2xl font-bold tracking-wide">Sign in to STUDIO 99</h1>
        <p class="mt-1 text-xs text-studio-muted">Access your client portal or studio operations</p>
      </div>

      <form class="studio-card space-y-4" @submit.prevent="handleLogin">
        <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs text-[#9E2A2B]">
          {{ errorMsg }}
        </div>

        <div>
          <label class="mb-1 block text-xs font-semibold">Email Address</label>
          <input
            v-model="email"
            type="email"
            required
            placeholder="you@example.com"
            class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm"
          />
        </div>

        <div>
          <label class="mb-1 block text-xs font-semibold">Password</label>
          <input
            v-model="password"
            type="password"
            required
            placeholder="••••••••"
            class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm"
          />
        </div>

        <button type="submit" :disabled="loading" class="btn-studio-dark w-full justify-center">
          {{ loading ? 'SIGNING IN...' : 'SIGN IN →' }}
        </button>

        <p class="text-center text-xs text-studio-muted">
          New to STUDIO 99?
          <RouterLink to="/register" class="font-semibold text-studio-ink underline">Create a client account</RouterLink>
        </p>
      </form>
    </div>
  </div>
</template>
