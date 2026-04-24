<script setup>
import { ref } from 'vue';
import { apiFetch } from '../api';

const props = defineProps({
  authState: {
    type: Object,
    default: null
  }
});

const emit = defineEmits(['authenticated', 'logout', 'navigate']);

const mode = ref('login');
const loading = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

const loginForm = ref({
  email: '',
  password: ''
});

const registerForm = ref({
  email: '',
  confirmEmail: '',
  password: '',
  phoneNumber: ''
});

async function submitLogin() {
  loading.value = true;
  errorMessage.value = '';
  successMessage.value = '';

  try {
    const response = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({
        email: loginForm.value.email.trim(),
        password: loginForm.value.password
      })
    });
    successMessage.value = '登入成功。';
    emit('authenticated', response);
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}

async function submitRegister() {
  loading.value = true;
  errorMessage.value = '';
  successMessage.value = '';

  if (registerForm.value.email.trim().toLowerCase() !== registerForm.value.confirmEmail.trim().toLowerCase()) {
    errorMessage.value = '兩次輸入的 Email 不相同。';
    loading.value = false;
    return;
  }

  try {
    const response = await apiFetch('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({
        email: registerForm.value.email.trim(),
        confirmEmail: registerForm.value.confirmEmail.trim(),
        password: registerForm.value.password,
        phoneNumber: registerForm.value.phoneNumber.trim() || null
      })
    });
    successMessage.value = '註冊成功。';
    emit('authenticated', response);
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <section class="content-grid">
    <article class="surface-card page-card">
      <div class="section-heading">
        <div>
          <p class="eyebrow">會員登入</p>
          <h2>登入或註冊 Wooden Studio 帳戶</h2>
        </div>
        <p class="section-copy">
          會員使用 Email + 密碼登入。
        </p>
      </div>

      <div v-if="props.authState?.token" class="info-block">
        <p class="info-block__title">已登入</p>
        <p>{{ props.authState.email }} 是 {{ props.authState.role === 'ADMIN' ? '管理員' : '會員' }}</p>
        <div class="inline-actions">
          <button class="button button--primary" type="button" @click="emit('navigate', 'member')">
            前往帳戶中心
          </button>
          <button class="button button--ghost" type="button" @click="emit('logout')">
            登出
          </button>
        </div>
      </div>

      <template v-else>
        <div class="tab-row">
          <button
            class="tab-button"
            :class="{ 'tab-button--active': mode === 'login' }"
            type="button"
            @click="mode = 'login'"
          >
            登入
          </button>
          <button
            class="tab-button"
            :class="{ 'tab-button--active': mode === 'register' }"
            type="button"
            @click="mode = 'register'"
          >
            註冊會員
          </button>
        </div>

        <form v-if="mode === 'login'" class="details-form" @submit.prevent="submitLogin">
          <label>
            <span>Email</span>
            <input v-model="loginForm.email" type="email" autocomplete="email" required />
          </label>
          <label>
            <span>密碼</span>
            <input v-model="loginForm.password" type="password" autocomplete="current-password" required />
          </label>
          <button class="button button--primary" :disabled="loading" type="submit">
            {{ loading ? '登入中...' : '登入' }}
          </button>
        </form>

        <form v-else class="details-form" @submit.prevent="submitRegister">
          <label>
            <span>Email *</span>
            <input v-model="registerForm.email" type="email" autocomplete="email" required />
          </label>
          <label>
            <span>再次輸入 Email *</span>
            <input v-model="registerForm.confirmEmail" type="email" autocomplete="email" required />
          </label>
          <label>
            <span>電話</span>
            <input v-model="registerForm.phoneNumber" type="tel" autocomplete="tel" placeholder="可留空" />
          </label>
          <label>
            <span>密碼 *</span>
            <input v-model="registerForm.password" type="password" autocomplete="new-password" minlength="8" required />
          </label>
          <button class="button button--primary" :disabled="loading" type="submit">
            {{ loading ? '註冊中...' : '註冊會員' }}
          </button>
        </form>

        <p v-if="errorMessage" class="inline-status inline-status--error">{{ errorMessage }}</p>
        <p v-if="successMessage" class="inline-status inline-status--success">{{ successMessage }}</p>
      </template>
    </article>
  </section>
</template>
