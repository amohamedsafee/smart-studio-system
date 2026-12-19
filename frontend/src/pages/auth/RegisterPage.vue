<script setup lang="ts">
import { ref } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const auth = useAuthStore();
const router = useRouter();

const fullName = ref('');
const email = ref('');
const phone = ref('');
const password = ref('');
const errorMsg = ref('');
const loading = ref(false);

async function handleRegister() {
  errorMsg.value = '';
  loading.value = true;
  try {
    await auth.register({
      fullName: fullName.value,
      email: email.value,
      phone: phone.value || undefined,
      password: password.value,
    });
    router.push('/client/dashboard');
  } catch (err: unknown) {
    const e = err as { response?: { data?: { message?: string } } };
    errorMsg.value = e.response?.data?.message || 'Registration failed. Please check your details.';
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
        <h1 class="mt-4 text-2xl font-bold">Create STUDIO 99 Account</h1>
        <p class="mt-1 text-xs text-studio-muted">Book portrait sessions and track your media delivery</p>
      </div>

      <form class="studio-card space-y-4" @submit.prevent="handleRegister">
        <div v-if="errorMsg" class="rounded-lg bg-[#FBEAE9] p-3 text-xs text-[#9E2A2B]">
          {{ errorMsg }}
        </div>

        <div>
          <label class="mb-1 block text-xs font-semibold">Full Name</label>
          <input v-model="fullName" type="text" required class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>

        <div>
          <label class="mb-1 block text-xs font-semibold">Email Address</label>
          <input v-model="email" type="email" required class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>

        <div>
          <label class="mb-1 block text-xs font-semibold">Phone (Optional)</label>
          <input v-model="phone" type="tel" class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>

        <div>
          <label class="mb-1 block text-xs font-semibold">Password (min 8 chars)</label>
          <input v-model="password" type="password" minlength="8" required class="w-full rounded-lg border border-studio-border px-3 py-2 text-sm" />
        </div>

        <button type="submit" :disabled="loading" class="btn-studio-dark w-full justify-center">
          {{ loading ? 'CREATING ACCOUNT...' : 'REGISTER →' }}
        </button>

        <p class="text-center text-xs text-studio-muted">
          Already registered?
          <RouterLink to="/login" class="font-semibold text-studio-ink underline">Sign in</RouterLink>
        </p>
      </form>
    </div>
  </div>
</template>
