<script setup>
import { ref } from 'vue';
import { apiFetch } from '../api';

const bookingReference = ref('');
const loading = ref(false);
const errorMessage = ref('');
const booking = ref(null);
const cancelLoading = ref(false);
const cancelError = ref('');
const cancelSuccess = ref('');

async function lookupBooking() {
  const reference = bookingReference.value.trim();
  if (!reference) {
    errorMessage.value = '請先輸入 booking reference。';
    booking.value = null;
    return;
  }

  loading.value = true;
  errorMessage.value = '';
  cancelError.value = '';
  cancelSuccess.value = '';

  try {
    booking.value = await apiFetch(`/api/bookings/reference/${reference}`);
  } catch (error) {
    booking.value = null;
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}

async function cancelBooking() {
  const reference = booking.value?.publicReference;
  if (!reference) {
    cancelError.value = 'Booking reference is missing.';
    return;
  }

  if (typeof window !== 'undefined' && !window.confirm('Cancel this booking?')) {
    return;
  }

  cancelLoading.value = true;
  cancelError.value = '';
  cancelSuccess.value = '';

  try {
    booking.value = await apiFetch(`/api/bookings/reference/${reference}/cancel`, {
      method: 'PATCH'
    });
    cancelSuccess.value = 'Booking cancelled.';
  } catch (error) {
    cancelError.value = error.message;
  } finally {
    cancelLoading.value = false;
  }
}

function translateStatus(status) {
  return (
    {
      PENDING_REVIEW: '等待確認',
      CONFIRMED: '已確認',
      CANCELLED: '已取消',
      EXPIRED: '已過期'
    }[status] || status
  );
}

function formatDateTime(value) {
  if (!value) {
    return '--';
  }

  return new Intl.DateTimeFormat('zh-HK', {
    year: 'numeric',
    month: 'numeric',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(value));
}

function formatMoney(value) {
  return new Intl.NumberFormat('en-HK', {
    style: 'currency',
    currency: 'HKD',
    maximumFractionDigits: 0
  }).format(Number(value || 0));
}

function getPaymentDeadlineDisplay(bookingValue) {
  if (!bookingValue) {
    return '--';
  }

  if (bookingValue.paymentDeadline) {
    return formatDateTime(bookingValue.paymentDeadline);
  }

  if (bookingValue.status === 'PENDING_REVIEW') {
    return '??????????????';
  }

  if (bookingValue.status === 'CONFIRMED') {
    return '???';
  }

  if (bookingValue.status === 'CANCELLED') {
    return '???';
  }

  if (bookingValue.status === 'EXPIRED') {
    return '???';
  }

  return '--';
}
</script>

<template>
  <section class="content-grid">
    <article class="surface-card page-card">
      <div class="section-heading">
        <div>
          <p class="eyebrow">預約查詢</p>
          <h2>輸入 booking reference，就可以查看預約狀態。</h2>
        </div>
        <p class="section-copy">
          如果未有會員帳戶，可以用 booking reference 查詢自己的預約資料或直接聯絡IG。
        </p>
      </div>

      <div class="lookup-row">
        <input
          v-model="bookingReference"
          class="field-card__input"
          type="text"
          placeholder="例如：3b7f0c-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
        />
        <button class="button button--primary" :disabled="loading" type="button" @click="lookupBooking">
          {{ loading ? '查詢中...' : '查詢預約' }}
        </button>
      </div>

      <p v-if="errorMessage" class="inline-status inline-status--error">{{ errorMessage }}</p>

      <article v-if="booking" class="lookup-card">
        <div class="lookup-card__header">
          <div>
            <p class="eyebrow">Booking Reference</p>
            <h3>{{ booking.publicReference }}</h3>
          </div>
          <span class="status-pill">{{ translateStatus(booking.status) }}</span>
        </div>

        <div class="lookup-grid">
          <div>
            <p class="lookup-grid__label">姓名</p>
            <p>{{ booking.customerName }}</p>
          </div>
          <div>
            <p class="lookup-grid__label">Email</p>
            <p>{{ booking.email || '--' }}</p>
          </div>
          <div>
            <p class="lookup-grid__label">人數</p>
            <p>{{ booking.numberOfPeople }} 位</p>
          </div>
          <div>
            <p class="lookup-grid__label">預約時間</p>
            <p>{{ formatDateTime(booking.createdAt) }}</p>
          </div>
          <div>
            <p class="lookup-grid__label">已訂時段</p>
            <p>{{ formatDateTime(booking.startTime) }} - {{ formatDateTime(booking.endTime) }}</p>
          </div>
          <div>
            <p class="lookup-grid__label">總價</p>
            <p>{{ formatMoney(booking.estimatedTotalPrice) }}</p>
          </div>
          <div>
            <p class="lookup-grid__label">付款狀態</p>
            <p>{{ getPaymentDeadlineDisplay(booking) }}</p>
          </div>
        </div>
        <div v-if="booking.status === 'PENDING_REVIEW'" class="lookup-card__actions">
          <button class="button button--ghost" :disabled="cancelLoading" type="button" @click="cancelBooking">
            {{ cancelLoading ? 'Cancelling...' : 'Cancel booking' }}
          </button>
        </div>
        <p v-if="cancelError" class="inline-status inline-status--error">{{ cancelError }}</p>
        <p v-if="cancelSuccess" class="inline-status inline-status--success">{{ cancelSuccess }}</p>
      </article>
    </article>
  </section>
</template>
