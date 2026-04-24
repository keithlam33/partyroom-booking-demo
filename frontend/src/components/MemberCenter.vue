<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import { API_BASE_URL, authorizedFetch } from '../api';

const props = defineProps({
  token: {
    type: String,
    default: ''
  },
  authState: {
    type: Object,
    default: null
  }
});

const emit = defineEmits(['logout']);

const weekdayLabels = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];

const loading = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

const profile = ref(null);
const bookings = ref([]);
const form = ref({
  phoneNumber: ''
});

const adminLoading = ref(false);
const adminError = ref('');
const adminSuccess = ref('');
const pendingBookings = ref([]);
const confirmedBookings = ref([]);
const proofDetails = ref({});
const proofPreviews = ref({});
const proofLoading = ref({});
const proofErrors = ref({});

const calendarMonth = ref(startOfMonth(new Date()));
const selectedConfirmedDate = ref(dateKeyFromDate(new Date()));

const isAdmin = computed(() => profile.value?.role === 'ADMIN' || props.authState?.role === 'ADMIN');
const confirmedBookingList = computed(() =>
  [...confirmedBookings.value].sort((left, right) => new Date(left.startTime) - new Date(right.startTime))
);
const confirmedBookingMap = computed(() => {
  const map = new Map();

  for (const booking of confirmedBookingList.value) {
    const key = dateKeyFromDate(new Date(booking.startTime));
    if (!map.has(key)) {
      map.set(key, []);
    }
    map.get(key).push(booking);
  }

  return map;
});
const todayKey = computed(() => dateKeyFromDate(new Date()));
const calendarMonthLabel = computed(() =>
  new Intl.DateTimeFormat('zh-HK', {
    year: 'numeric',
    month: 'long'
  }).format(calendarMonth.value)
);
const monthBookingCount = computed(() =>
  calendarDays.value
    .filter((day) => day.isCurrentMonth)
    .reduce((sum, day) => sum + day.bookingCount, 0)
);
const calendarDays = computed(() => buildCalendarDays(calendarMonth.value, confirmedBookingMap.value));
const selectedConfirmedBookings = computed(() =>
  confirmedBookingMap.value.get(selectedConfirmedDate.value) || []
);
const selectedConfirmedDateLabel = computed(() => formatDate(selectedConfirmedDate.value));

onMounted(async () => {
  if (props.token) {
    await loadMemberData();
  }
});

onBeforeUnmount(() => {
  Object.values(proofPreviews.value).forEach((preview) => {
    if (preview?.url) {
      URL.revokeObjectURL(preview.url);
    }
  });
});

watch(
  () => props.token,
  async (newToken) => {
    clearMessages();

    if (newToken) {
      await loadMemberData();
      return;
    }

    profile.value = null;
    bookings.value = [];
    pendingBookings.value = [];
    confirmedBookings.value = [];
    form.value = {
      phoneNumber: ''
    };
  }
);

async function loadMemberData() {
  loading.value = true;
  clearMessages();

  try {
    const profileData = await authorizedFetch('/api/me', props.token);
    profile.value = profileData;
    form.value = {
      phoneNumber: profileData.phoneNumber || ''
    };

    if (profileData.role === 'ADMIN') {
      bookings.value = [];
      await loadAdminData();
      return;
    }

    bookings.value = await authorizedFetch('/api/me/bookings', props.token);
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}

async function loadAdminData() {
  if (!props.token) {
    return;
  }

  adminLoading.value = true;
  adminError.value = '';
  adminSuccess.value = '';

  try {
    const [pendingData, confirmedData] = await Promise.all([
      authorizedFetch('/api/admin/bookings/pending', props.token),
      authorizedFetch('/api/admin/bookings/confirmed', props.token)
    ]);
    pendingBookings.value = pendingData;
    confirmedBookings.value = confirmedData;
  } catch (error) {
    adminError.value = error.message;
  } finally {
    adminLoading.value = false;
  }
}

async function saveProfile() {
  loading.value = true;
  clearMessages();

  try {
    const updated = await authorizedFetch('/api/me/profile', props.token, {
      method: 'PUT',
      body: JSON.stringify({
        phoneNumber: form.value.phoneNumber.trim() || null
      })
    });
    profile.value = updated;
    successMessage.value = '帳戶資料已更新。';
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}

async function loadPaymentProof(bookingId) {
  setObjectValue(proofLoading, bookingId, true);
  setObjectValue(proofErrors, bookingId, '');

  try {
    const proof = await authorizedFetch(`/api/admin/bookings/${bookingId}/payment-proof`, props.token);
    setObjectValue(proofDetails, bookingId, proof);

    const existingPreview = proofPreviews.value[bookingId];
    if (existingPreview?.url) {
      URL.revokeObjectURL(existingPreview.url);
    }

    const response = await fetch(
      `${API_BASE_URL}/api/admin/bookings/payment-proofs/${proof.paymentProofId}/file`,
      {
        headers: {
          Authorization: `Bearer ${props.token}`
        }
      }
    );

    if (!response.ok) {
      throw new Error(`付款證明檔案讀取失敗。HTTP ${response.status}`);
    }

    const blob = await response.blob();
    setObjectValue(proofPreviews, bookingId, {
      url: URL.createObjectURL(blob),
      type: blob.type || 'application/octet-stream'
    });
  } catch (error) {
    setObjectValue(proofErrors, bookingId, error.message);
  } finally {
    setObjectValue(proofLoading, bookingId, false);
  }
}

async function confirmBooking(bookingId) {
  adminLoading.value = true;
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await authorizedFetch(`/api/admin/bookings/${bookingId}/confirm`, props.token, {
      method: 'PATCH',
      body: JSON.stringify({
        reviewNote: 'Payment approved by admin.'
      })
    });
    adminSuccess.value = '預約已確認。';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  } finally {
    adminLoading.value = false;
  }
}

async function cancelBooking(bookingId) {
  if (typeof window !== 'undefined' && !window.confirm('確定取消這個預約？')) {
    return;
  }

  adminLoading.value = true;
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await authorizedFetch(`/api/admin/bookings/${bookingId}/cancel`, props.token, {
      method: 'PATCH',
      body: JSON.stringify({
        reviewNote: 'Cancelled by admin.'
      })
    });
    adminSuccess.value = '預約已取消。';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  } finally {
    adminLoading.value = false;
  }
}

async function cancelMemberBooking(bookingId) {
  if (typeof window !== 'undefined' && !window.confirm('Cancel this booking?')) {
    return;
  }

  loading.value = true;
  errorMessage.value = '';
  successMessage.value = '';

  try {
    const bookingToCancel = bookings.value.find((item) => item.bookingId === bookingId);
    if (!bookingToCancel?.publicReference) {
      throw new Error('Booking reference is missing.');
    }

    await authorizedFetch(`/api/bookings/reference/${bookingToCancel.publicReference}/cancel`, props.token, {
      method: 'PATCH'
    });
    successMessage.value = 'Booking cancelled.';
    bookings.value = await authorizedFetch('/api/me/bookings', props.token);
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}

function moveCalendarMonth(offset) {
  calendarMonth.value = new Date(
    calendarMonth.value.getFullYear(),
    calendarMonth.value.getMonth() + offset,
    1
  );

  if (!isDateInMonth(selectedConfirmedDate.value, calendarMonth.value)) {
    selectedConfirmedDate.value = dateKeyFromDate(calendarMonth.value);
  }
}

function goToTodayMonth() {
  const today = new Date();
  calendarMonth.value = startOfMonth(today);
  selectedConfirmedDate.value = dateKeyFromDate(today);
}

function selectCalendarDay(day) {
  selectedConfirmedDate.value = day.key;

  if (!day.isCurrentMonth) {
    calendarMonth.value = startOfMonth(day.date);
  }
}

function buildCalendarDays(monthDate, bookingMap) {
  const firstDayOfMonth = startOfMonth(monthDate);
  const calendarStart = new Date(firstDayOfMonth);
  calendarStart.setDate(firstDayOfMonth.getDate() - firstDayOfMonth.getDay());

  return Array.from({ length: 42 }, (_, index) => {
    const date = new Date(calendarStart);
    date.setDate(calendarStart.getDate() + index);

    const key = dateKeyFromDate(date);
    const bookingsForDay = bookingMap.get(key) || [];

    return {
      key,
      date,
      isCurrentMonth: date.getMonth() === monthDate.getMonth(),
      isToday: key === todayKey.value,
      isSelected: key === selectedConfirmedDate.value,
      bookingCount: bookingsForDay.length
    };
  });
}

function isDateInMonth(dateKey, monthDate) {
  if (!dateKey) {
    return false;
  }

  const [year, month] = dateKey.split('-').map(Number);
  return year === monthDate.getFullYear() && month === monthDate.getMonth() + 1;
}

function startOfMonth(date) {
  return new Date(date.getFullYear(), date.getMonth(), 1);
}

function dateKeyFromDate(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

function proofFor(bookingId) {
  return proofDetails.value[bookingId] || null;
}

function previewFor(bookingId) {
  return proofPreviews.value[bookingId] || null;
}

function proofErrorFor(bookingId) {
  return proofErrors.value[bookingId] || '';
}

function isProofLoading(bookingId) {
  return Boolean(proofLoading.value[bookingId]);
}

function setObjectValue(targetRef, key, value) {
  targetRef.value = {
    ...targetRef.value,
    [key]: value
  };
}

function clearMessages() {
  errorMessage.value = '';
  successMessage.value = '';
}

function pad(value) {
  return String(value).padStart(2, '0');
}

function formatDate(value) {
  if (!value) {
    return '--';
  }

  const date = new Date(`${value}T00:00:00`);
  return `${date.getDate()}/${date.getMonth() + 1}/${date.getFullYear()} ${weekdayLabels[date.getDay()]}`;
}

function formatDateTime(value) {
  if (!value) {
    return '--';
  }

  return formatDateTimeObject(new Date(value));
}

function formatDateTimeObject(date) {
  return `${date.getDate()}/${date.getMonth() + 1}/${date.getFullYear()} ${
    weekdayLabels[date.getDay()]
  } ${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

function formatDateRange(startValue, endValue) {
  const start = startValue instanceof Date ? startValue : new Date(startValue);
  const end = endValue instanceof Date ? endValue : new Date(endValue);
  const startDateKey = dateKeyFromDate(start);
  const endDateKey = dateKeyFromDate(end);

  if (startDateKey === endDateKey) {
    return `${formatDateTimeObject(start)} - ${pad(end.getHours())}:${pad(end.getMinutes())}`;
  }

  return `${formatDateTimeObject(start)} - ${formatDateTimeObject(end)}`;
}

function formatMoney(value) {
  return new Intl.NumberFormat('en-HK', {
    style: 'currency',
    currency: 'HKD',
    maximumFractionDigits: 0
  }).format(Number(value || 0));
}

function translateStatus(status) {
  return (
    {
      PENDING_REVIEW: '待確認付款',
      CONFIRMED: '已確認',
      CANCELLED: '已取消',
      EXPIRED: '已過期'
    }[status] || status
  );
}
</script>

<template>
  <section class="content-grid">
    <article class="surface-card page-card">
      <div class="section-heading">
        <div>
          <p class="eyebrow">{{ isAdmin ? 'Admin Center' : 'Member Center' }}</p>
          <h2>{{ isAdmin ? '管理中心' : '帳戶中心' }}</h2>
        </div>
        <p class="section-copy">
          {{
            isAdmin
              ? 'Admin 可以查看待確認付款、已確認預約月曆和每日 booking 詳情。'
              : '會員可以查看自己的帳戶資料和預約紀錄。'
          }}
        </p>
      </div>

      <div v-if="!token" class="info-block">
        <p class="info-block__title">需要登入</p>
        <p>請先登入才可以查看帳戶資料。</p>
      </div>

      <template v-else>
        <div v-if="errorMessage" class="inline-status inline-status--error">{{ errorMessage }}</div>
        <div v-if="successMessage" class="inline-status inline-status--success">{{ successMessage }}</div>

        <div v-if="profile" class="profile-grid">
          <div class="profile-card">
            <p class="eyebrow">帳戶資料</p>
            <h3>{{ profile.email }}</h3>
            <p class="section-copy">帳戶 ID：{{ profile.userId }}</p>
            <p class="section-copy">身份：{{ profile.role === 'ADMIN' ? '管理員' : '會員' }}</p>
            <p class="section-copy">Email：{{ profile.email }}</p>
            <p class="section-copy">加入日期：{{ formatDate(profile.joinDate) }}</p>
            <button class="button button--ghost" type="button" @click="emit('logout')">
              登出
            </button>
          </div>

          <form v-if="!isAdmin" class="details-form profile-card" @submit.prevent="saveProfile">
            <p class="eyebrow">更新帳戶資料</p>
            <label>
              <span>電話</span>
              <input v-model="form.phoneNumber" type="tel" placeholder="可留空" />
            </label>
            <button class="button button--primary" :disabled="loading" type="submit">
              {{ loading ? '更新中...' : '更新帳戶資料' }}
            </button>
          </form>
        </div>

        <div v-if="isAdmin" class="admin-dashboard">
          <div class="admin-toolbar">
            <div>
              <p class="eyebrow">Booking 管理</p>
              <h3>今日營運用的內部頁面</h3>
            </div>
            <button class="button button--ghost" :disabled="adminLoading" type="button" @click="loadAdminData">
              {{ adminLoading ? '刷新中...' : '刷新資料' }}
            </button>
          </div>

          <p v-if="adminError" class="inline-status inline-status--error">{{ adminError }}</p>
          <p v-if="adminSuccess" class="inline-status inline-status--success">{{ adminSuccess }}</p>

          <section class="admin-section">
            <div class="planner-step__header planner-step__header--compact">
              <span>Pending Payment</span>
              <h3>待確認付款</h3>
            </div>

            <div v-if="adminLoading && !pendingBookings.length" class="inline-status">正在載入待確認預約...</div>
            <div v-else-if="!pendingBookings.length" class="inline-status">暫時沒有待確認付款。</div>

            <article v-for="booking in pendingBookings" :key="booking.bookingId" class="admin-booking-card">
              <div class="admin-booking-card__main">
                <p class="booking-record-card__title">{{ booking.publicReference }}</p>
                <p class="booking-record-card__meta">狀態：{{ translateStatus(booking.status) }}</p>
                <p class="booking-record-card__meta">客人：{{ booking.customerName || '--' }}</p>
                <p class="booking-record-card__meta">Email：{{ booking.email || '--' }}</p>
                <p class="booking-record-card__meta">電話：{{ booking.phoneNumber || '--' }}</p>
                <p class="booking-record-card__meta">時間：{{ formatDateRange(booking.startTime, booking.endTime) }}</p>
                <p class="booking-record-card__meta">
                  人數：{{ booking.numberOfPeople }} 位，總價：{{ formatMoney(booking.estimatedTotalPrice) }}，
                  訂金：{{ formatMoney(booking.depositAmount) }}
                </p>
                <p v-if="booking.paymentDeadline" class="booking-record-card__meta">
                  付款限期：{{ formatDateTime(booking.paymentDeadline) }}
                </p>
                <p v-if="booking.adminNote" class="booking-record-card__meta">
                  Admin note：{{ booking.adminNote }}
                </p>
              </div>

              <div class="admin-booking-card__actions">
                <button
                  class="button button--ghost"
                  :disabled="isProofLoading(booking.bookingId)"
                  type="button"
                  @click="loadPaymentProof(booking.bookingId)"
                >
                  {{ isProofLoading(booking.bookingId) ? '讀取中...' : '查看付款證明' }}
                </button>
                <button
                  class="button button--primary"
                  :disabled="adminLoading"
                  type="button"
                  @click="confirmBooking(booking.bookingId)"
                >
                  確認已收款
                </button>
                <button class="button button--ghost" :disabled="adminLoading" type="button" @click="cancelBooking(booking.bookingId)">
                  取消
                </button>
              </div>

              <div v-if="proofFor(booking.bookingId)" class="payment-proof-preview">
                <p class="booking-record-card__meta">
                  PayMe reference：{{ proofFor(booking.bookingId).paymentReference || '--' }}
                </p>
                <p class="booking-record-card__meta">
                  上載時間：{{ formatDateTime(proofFor(booking.bookingId).submittedAt) }}
                </p>

                <img
                  v-if="previewFor(booking.bookingId)?.type?.startsWith('image/')"
                  class="payment-proof-preview__image"
                  :src="previewFor(booking.bookingId).url"
                  alt="付款證明"
                />
                <iframe
                  v-else-if="previewFor(booking.bookingId)?.type === 'application/pdf'"
                  class="payment-proof-preview__pdf"
                  :src="previewFor(booking.bookingId).url"
                  title="付款證明 PDF"
                ></iframe>
                <a
                  v-else-if="previewFor(booking.bookingId)?.url"
                  class="button button--ghost"
                  :href="previewFor(booking.bookingId).url"
                  target="_blank"
                  rel="noreferrer"
                >
                  開啟付款證明檔案
                </a>
              </div>

              <p v-if="proofErrorFor(booking.bookingId)" class="inline-status inline-status--error">
                {{ proofErrorFor(booking.bookingId) }}
              </p>
            </article>
          </section>

          <section class="admin-section">
            <div class="planner-step__header planner-step__header--compact">
              <span>Confirmed Calendar</span>
              <h3>已確認預約月曆</h3>
            </div>

            <div class="admin-calendar-toolbar">
              <button class="button button--ghost" type="button" @click="moveCalendarMonth(-1)">上月</button>

              <div class="admin-calendar-toolbar__label">
                <h4>{{ calendarMonthLabel }}</h4>
                <p>本月共有 {{ monthBookingCount }} 個已確認預約</p>
              </div>

              <div class="admin-calendar-toolbar__actions">
                <button class="button button--ghost" type="button" @click="goToTodayMonth">今天</button>
                <button class="button button--ghost" type="button" @click="moveCalendarMonth(1)">下月</button>
              </div>
            </div>

            <div class="admin-calendar">
              <div v-for="weekday in weekdayLabels" :key="weekday" class="admin-calendar__weekday">
                {{ weekday }}
              </div>

              <button
                v-for="day in calendarDays"
                :key="day.key"
                type="button"
                class="admin-calendar__day"
                :class="{
                  'admin-calendar__day--other-month': !day.isCurrentMonth,
                  'admin-calendar__day--selected': day.isSelected,
                  'admin-calendar__day--today': day.isToday,
                  'admin-calendar__day--has-bookings': day.bookingCount > 0
                }"
                @click="selectCalendarDay(day)"
              >
                <span class="admin-calendar__day-number">{{ day.date.getDate() }}</span>
                <span v-if="day.bookingCount > 0" class="admin-calendar__day-count">
                  {{ day.bookingCount }} 單
                </span>
                <span v-else class="admin-calendar__day-empty">0 單</span>
              </button>
            </div>

            <div class="admin-calendar-detail">
              <div class="planner-step__header planner-step__header--compact">
                <span>Selected Date</span>
                <h3>{{ selectedConfirmedDateLabel }}</h3>
              </div>

              <p class="section-copy">
                當日共有 {{ selectedConfirmedBookings.length }} 個已確認預約。你可以切換月份查看過去或未來的 booking。
              </p>

              <div v-if="!selectedConfirmedBookings.length" class="inline-status">此日暫時沒有已確認預約。</div>

              <article
                v-for="booking in selectedConfirmedBookings"
                :key="booking.bookingId"
                class="booking-record-card"
              >
                <div>
                  <p class="booking-record-card__title">{{ booking.publicReference }}</p>
                  <p class="booking-record-card__meta">時間：{{ formatDateRange(booking.startTime, booking.endTime) }}</p>
                  <p class="booking-record-card__meta">客人：{{ booking.customerName || '--' }}</p>
                  <p class="booking-record-card__meta">電話：{{ booking.phoneNumber || '--' }}</p>
                  <p v-if="booking.adminNote" class="booking-record-card__meta">
                    Admin note：{{ booking.adminNote }}
                  </p>
                </div>

                <div class="booking-record-card__aside">
                  <p class="booking-record-card__meta">{{ booking.numberOfPeople }} 位</p>
                  <p class="booking-record-card__meta">{{ formatMoney(booking.estimatedTotalPrice) }}</p>
                  <button class="button button--ghost" :disabled="adminLoading" type="button" @click="cancelBooking(booking.bookingId)">
                    Cancel
                  </button>
                </div>
              </article>
            </div>
          </section>
        </div>

        <div v-else class="booking-records">
          <div class="planner-step__header planner-step__header--compact">
            <span>Booking</span>
            <h3>預約</h3>
          </div>

          <div v-if="loading && !bookings.length" class="inline-status">正在載入 booking 紀錄...</div>
          <div v-else-if="!bookings.length" class="inline-status">暫時沒有 booking 紀錄。</div>

          <article v-for="booking in bookings" :key="booking.bookingId" class="booking-record-card">
            <div>
              <p class="booking-record-card__title">{{ booking.publicReference }}</p>
              <p class="booking-record-card__meta">狀態：{{ translateStatus(booking.status) }}</p>
              <p class="booking-record-card__meta">建立時間：{{ formatDateTime(booking.createdAt) }}</p>
              <p class="booking-record-card__meta">預約時間：{{ formatDateRange(booking.startTime, booking.endTime) }}</p>
            </div>

            <div class="booking-record-card__aside">
              <p class="booking-record-card__meta">人數：{{ booking.numberOfPeople }} 位</p>
              <p class="booking-record-card__meta">總價：{{ formatMoney(booking.estimatedTotalPrice) }}</p>
              <button
                v-if="booking.status === 'PENDING_REVIEW'"
                class="button button--ghost"
                :disabled="loading"
                type="button"
                @click="cancelMemberBooking(booking.bookingId)"
              >
                Cancel
              </button>
            </div>
          </article>
        </div>
      </template>
    </article>
  </section>
</template>
