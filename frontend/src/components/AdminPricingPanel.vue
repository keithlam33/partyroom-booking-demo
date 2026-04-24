<script setup>
import { computed, onMounted, ref } from 'vue';
import { adminFetch, apiFetch } from '../api';

const TOKEN_STORAGE_KEY = 'woodenstudio_admin_token';

const discountTypeOptions = [
  { label: 'Percentage', value: 'PERCENTAGE' },
  { label: 'Fixed amount', value: 'FIXED_AMOUNT' }
];

const guestTierOptions = [
  { label: 'All guest tiers', value: '' },
  { label: '2-3 guests', value: 'TWO_TO_THREE' },
  { label: '4+ guests', value: 'FOUR_OR_MORE' }
];

const pricingDayTypeOptions = [
  { label: 'All day types', value: '' },
  { label: 'Weekday only', value: 'WEEKDAY' },
  { label: 'Holiday / Fri-Sun only', value: 'HOLIDAY' }
];

const loginForm = ref({
  email: '',
  password: ''
});

const token = ref('');
const authLoading = ref(false);
const authError = ref('');

const adminLoading = ref(false);
const adminError = ref('');
const adminSuccess = ref('');

const holidays = ref([]);
const promotions = ref([]);
const coupons = ref([]);

const holidayForm = ref({
  date: '',
  note: ''
});

const promotionForm = ref(defaultPromotionForm());
const couponForm = ref(defaultCouponForm());

const isAuthenticated = computed(() => Boolean(token.value));

onMounted(async () => {
  if (typeof window === 'undefined') {
    return;
  }

  const savedToken = window.localStorage.getItem(TOKEN_STORAGE_KEY);
  if (!savedToken) {
    return;
  }

  token.value = savedToken;
  await loadAdminData();
});

async function login() {
  authLoading.value = true;
  authError.value = '';
  adminSuccess.value = '';

  try {
    const response = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({
        email: loginForm.value.email,
        password: loginForm.value.password
      })
    });

    token.value = response.token;
    if (typeof window !== 'undefined') {
      window.localStorage.setItem(TOKEN_STORAGE_KEY, response.token);
    }
    await loadAdminData();
  } catch (error) {
    authError.value = error.message;
  } finally {
    authLoading.value = false;
  }
}

function logout() {
  token.value = '';
  holidays.value = [];
  promotions.value = [];
  coupons.value = [];
  adminError.value = '';
  adminSuccess.value = '';
  if (typeof window !== 'undefined') {
    window.localStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

async function loadAdminData() {
  if (!token.value) {
    return;
  }

  adminLoading.value = true;
  adminError.value = '';

  try {
    const [holidayData, promotionData, couponData] = await Promise.all([
      adminFetch('/api/admin/pricing/holidays', token.value),
      adminFetch('/api/admin/pricing/promotions', token.value),
      adminFetch('/api/admin/pricing/coupons', token.value)
    ]);
    holidays.value = holidayData;
    promotions.value = promotionData;
    coupons.value = couponData;
  } catch (error) {
    adminError.value = error.message;
  } finally {
    adminLoading.value = false;
  }
}

async function saveHoliday() {
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await adminFetch('/api/admin/pricing/holidays', token.value, {
      method: 'POST',
      body: JSON.stringify({
        date: holidayForm.value.date,
        note: normalizeOptionalText(holidayForm.value.note)
      })
    });

    holidayForm.value = {
      date: '',
      note: ''
    };
    adminSuccess.value = 'Holiday pricing date saved.';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  }
}

async function removeHoliday(date) {
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await adminFetch(`/api/admin/pricing/holidays/${date}`, token.value, {
      method: 'DELETE'
    });
    adminSuccess.value = 'Holiday pricing date removed.';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  }
}

async function createPromotion() {
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await adminFetch('/api/admin/pricing/promotions', token.value, {
      method: 'POST',
      body: JSON.stringify({
        name: promotionForm.value.name,
        description: normalizeOptionalText(promotionForm.value.description),
        discountType: promotionForm.value.discountType,
        discountValue: toNumber(promotionForm.value.discountValue),
        startDate: promotionForm.value.startDate,
        endDate: promotionForm.value.endDate,
        guestTier: normalizeOptionalEnum(promotionForm.value.guestTier),
        minPeople: normalizeOptionalNumber(promotionForm.value.minPeople),
        minDurationHours: normalizeOptionalNumber(promotionForm.value.minDurationHours),
        pricingDayType: normalizeOptionalEnum(promotionForm.value.pricingDayType),
        active: promotionForm.value.active
      })
    });

    promotionForm.value = defaultPromotionForm();
    adminSuccess.value = 'Promotion created.';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  }
}

async function togglePromotion(item) {
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await adminFetch(`/api/admin/pricing/promotions/${item.id}/status`, token.value, {
      method: 'PATCH',
      body: JSON.stringify({
        active: !item.active
      })
    });
    adminSuccess.value = 'Promotion status updated.';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  }
}

async function createCoupon() {
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await adminFetch('/api/admin/pricing/coupons', token.value, {
      method: 'POST',
      body: JSON.stringify({
        code: couponForm.value.code,
        name: couponForm.value.name,
        description: normalizeOptionalText(couponForm.value.description),
        discountType: couponForm.value.discountType,
        discountValue: toNumber(couponForm.value.discountValue),
        startDate: couponForm.value.startDate,
        endDate: couponForm.value.endDate,
        guestTier: normalizeOptionalEnum(couponForm.value.guestTier),
        minPeople: normalizeOptionalNumber(couponForm.value.minPeople),
        minDurationHours: normalizeOptionalNumber(couponForm.value.minDurationHours),
        pricingDayType: normalizeOptionalEnum(couponForm.value.pricingDayType),
        usageLimit: normalizeOptionalNumber(couponForm.value.usageLimit),
        active: couponForm.value.active
      })
    });

    couponForm.value = defaultCouponForm();
    adminSuccess.value = 'Coupon created.';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  }
}

async function toggleCoupon(item) {
  adminError.value = '';
  adminSuccess.value = '';

  try {
    await adminFetch(`/api/admin/pricing/coupons/${item.id}/status`, token.value, {
      method: 'PATCH',
      body: JSON.stringify({
        active: !item.active
      })
    });
    adminSuccess.value = 'Coupon status updated.';
    await loadAdminData();
  } catch (error) {
    adminError.value = error.message;
  }
}

function defaultPromotionForm() {
  const today = getTodayString();
  return {
    name: '',
    description: '',
    discountType: 'PERCENTAGE',
    discountValue: '',
    startDate: today,
    endDate: today,
    guestTier: '',
    minPeople: '',
    minDurationHours: '',
    pricingDayType: '',
    active: true
  };
}

function defaultCouponForm() {
  const today = getTodayString();
  return {
    code: '',
    name: '',
    description: '',
    discountType: 'PERCENTAGE',
    discountValue: '',
    startDate: today,
    endDate: today,
    guestTier: '',
    minPeople: '',
    minDurationHours: '',
    pricingDayType: '',
    usageLimit: '',
    active: true
  };
}

function getTodayString() {
  const now = new Date();
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
}

function pad(value) {
  return String(value).padStart(2, '0');
}

function normalizeOptionalText(value) {
  const trimmed = String(value || '').trim();
  return trimmed ? trimmed : null;
}

function normalizeOptionalEnum(value) {
  return value || null;
}

function normalizeOptionalNumber(value) {
  if (value === '' || value === null || value === undefined) {
    return null;
  }
  const parsed = Number(value);
  return Number.isNaN(parsed) ? null : parsed;
}

function toNumber(value) {
  return Number(value);
}

function formatDateRange(startDate, endDate) {
  return `${startDate} to ${endDate}`;
}

function describeConstraints(item) {
  const parts = [];

  if (item.guestTier) {
    parts.push(item.guestTier === 'TWO_TO_THREE' ? '2-3 guests' : '4+ guests');
  }
  if (item.minPeople) {
    parts.push(`min ${item.minPeople} guests`);
  }
  if (item.minDurationHours) {
    parts.push(`min ${item.minDurationHours} hours`);
  }
  if (item.pricingDayType) {
    parts.push(item.pricingDayType === 'WEEKDAY' ? 'weekday only' : 'holiday / Fri-Sun only');
  }

  return parts.length > 0 ? parts.join(' | ') : 'No extra filter';
}

function formatDiscount(item) {
  if (item.discountType === 'PERCENTAGE') {
    return `${item.discountValue}% off`;
  }
  return `HK$${item.discountValue} off`;
}
</script>

<template>
  <section id="admin" class="admin-shell surface-card">
    <div class="section-heading">
      <div>
        <p class="eyebrow">Admin Pricing</p>
        <h2>Owner controls for holiday dates, activities, and coupon codes.</h2>
      </div>
      <p class="section-copy">
        Use this panel to switch a specific date into holiday pricing, create discount activities,
        and manage coupon codes without touching the database manually.
      </p>
    </div>

    <div v-if="!isAuthenticated" class="admin-login-grid">
      <form class="details-form admin-card" @submit.prevent="login">
        <div class="planner-step__header planner-step__header--compact">
          <span>Admin Login</span>
          <h3>Sign in to manage pricing</h3>
        </div>

        <label>
          <span>Email</span>
          <input v-model="loginForm.email" type="email" required />
        </label>

        <label>
          <span>Password</span>
          <input v-model="loginForm.password" type="password" required />
        </label>

        <button class="button button--primary" :disabled="authLoading" type="submit">
          {{ authLoading ? 'Signing in...' : 'Login' }}
        </button>

        <p v-if="authError" class="inline-status inline-status--error">{{ authError }}</p>
      </form>

      <article class="admin-card admin-card--note">
        <p class="eyebrow">Owner Note</p>
        <h3>Backend requirement</h3>
        <p>
          This login uses the admin account created from your backend bootstrap environment values.
          After login, the panel reads the protected Spring Boot admin pricing API with JWT.
        </p>
      </article>
    </div>

    <template v-else>
      <div class="admin-toolbar">
        <p class="helper-text">
          The built-in <strong>4+ Guests 10% Off</strong> promotion should appear here after the
          backend bootstrap runs.
        </p>

        <div class="admin-toolbar__actions">
          <button class="button button--ghost" type="button" @click="loadAdminData">
            {{ adminLoading ? 'Refreshing...' : 'Refresh data' }}
          </button>
          <button class="button button--ghost" type="button" @click="logout">Logout</button>
        </div>
      </div>

      <p v-if="adminError" class="inline-status inline-status--error">{{ adminError }}</p>
      <p v-if="adminSuccess" class="inline-status inline-status--success">{{ adminSuccess }}</p>

      <div class="admin-grid">
        <article class="admin-card">
          <div class="planner-step__header planner-step__header--compact">
            <span>Holiday Dates</span>
            <h3>Manual holiday pricing switch</h3>
          </div>

          <form class="details-form" @submit.prevent="saveHoliday">
            <label>
              <span>Date</span>
              <input v-model="holidayForm.date" type="date" required />
            </label>

            <label>
              <span>Note</span>
              <input
                v-model="holidayForm.note"
                type="text"
                placeholder="Public holiday, special event, etc."
              />
            </label>

            <button class="button button--primary" type="submit">Save holiday pricing date</button>
          </form>

          <div class="admin-list">
            <article v-for="holiday in holidays" :key="holiday.id" class="admin-list__item">
              <div>
                <p class="admin-list__title">{{ holiday.dateLabel }}</p>
                <p class="admin-list__meta">{{ holiday.note || 'No note' }}</p>
              </div>
              <button class="button button--ghost" type="button" @click="removeHoliday(holiday.date)">
                Remove
              </button>
            </article>
            <p v-if="!holidays.length" class="helper-text">No manual holiday date yet.</p>
          </div>
        </article>

        <article class="admin-card">
          <div class="planner-step__header planner-step__header--compact">
            <span>Promotions</span>
            <h3>Create discount activity</h3>
          </div>

          <form class="details-form" @submit.prevent="createPromotion">
            <label>
              <span>Promotion name</span>
              <input v-model="promotionForm.name" type="text" required />
            </label>

            <label>
              <span>Description</span>
              <input v-model="promotionForm.description" type="text" />
            </label>

            <div class="admin-form-grid">
              <label>
                <span>Discount type</span>
                <select v-model="promotionForm.discountType" class="field-card__input">
                  <option v-for="option in discountTypeOptions" :key="option.value" :value="option.value">
                    {{ option.label }}
                  </option>
                </select>
              </label>

              <label>
                <span>Discount value</span>
                <input v-model="promotionForm.discountValue" type="number" min="0.01" step="0.01" required />
              </label>

              <label>
                <span>Start date</span>
                <input v-model="promotionForm.startDate" type="date" required />
              </label>

              <label>
                <span>End date</span>
                <input v-model="promotionForm.endDate" type="date" required />
              </label>

              <label>
                <span>Guest tier</span>
                <select v-model="promotionForm.guestTier" class="field-card__input">
                  <option v-for="option in guestTierOptions" :key="option.value" :value="option.value">
                    {{ option.label }}
                  </option>
                </select>
              </label>

              <label>
                <span>Day type</span>
                <select v-model="promotionForm.pricingDayType" class="field-card__input">
                  <option
                    v-for="option in pricingDayTypeOptions"
                    :key="option.value"
                    :value="option.value"
                  >
                    {{ option.label }}
                  </option>
                </select>
              </label>

              <label>
                <span>Min guests</span>
                <input v-model="promotionForm.minPeople" type="number" min="1" />
              </label>

              <label>
                <span>Min duration</span>
                <input v-model="promotionForm.minDurationHours" type="number" min="1" />
              </label>
            </div>

            <label class="checkbox-row">
              <input v-model="promotionForm.active" type="checkbox" />
              <span>Active immediately</span>
            </label>

            <button class="button button--primary" type="submit">Create promotion</button>
          </form>

          <div class="admin-list">
            <article v-for="promotion in promotions" :key="promotion.id" class="admin-list__item admin-list__item--stack">
              <div>
                <p class="admin-list__title">{{ promotion.name }}</p>
                <p class="admin-list__meta">{{ formatDiscount(promotion) }}</p>
                <p class="admin-list__meta">{{ formatDateRange(promotion.startDate, promotion.endDate) }}</p>
                <p class="admin-list__meta">{{ describeConstraints(promotion) }}</p>
              </div>

              <div class="admin-list__actions">
                <span class="status-pill" :class="{ 'status-pill--inactive': !promotion.active }">
                  {{ promotion.active ? 'Active' : 'Inactive' }}
                </span>
                <button class="button button--ghost" type="button" @click="togglePromotion(promotion)">
                  {{ promotion.active ? 'Disable' : 'Enable' }}
                </button>
              </div>
            </article>
          </div>
        </article>

        <article class="admin-card">
          <div class="planner-step__header planner-step__header--compact">
            <span>Coupons</span>
            <h3>Create coupon code</h3>
          </div>

          <form class="details-form" @submit.prevent="createCoupon">
            <div class="admin-form-grid">
              <label>
                <span>Code</span>
                <input v-model="couponForm.code" type="text" required />
              </label>

              <label>
                <span>Name</span>
                <input v-model="couponForm.name" type="text" required />
              </label>
            </div>

            <label>
              <span>Description</span>
              <input v-model="couponForm.description" type="text" />
            </label>

            <div class="admin-form-grid">
              <label>
                <span>Discount type</span>
                <select v-model="couponForm.discountType" class="field-card__input">
                  <option v-for="option in discountTypeOptions" :key="option.value" :value="option.value">
                    {{ option.label }}
                  </option>
                </select>
              </label>

              <label>
                <span>Discount value</span>
                <input v-model="couponForm.discountValue" type="number" min="0.01" step="0.01" required />
              </label>

              <label>
                <span>Start date</span>
                <input v-model="couponForm.startDate" type="date" required />
              </label>

              <label>
                <span>End date</span>
                <input v-model="couponForm.endDate" type="date" required />
              </label>

              <label>
                <span>Guest tier</span>
                <select v-model="couponForm.guestTier" class="field-card__input">
                  <option v-for="option in guestTierOptions" :key="option.value" :value="option.value">
                    {{ option.label }}
                  </option>
                </select>
              </label>

              <label>
                <span>Day type</span>
                <select v-model="couponForm.pricingDayType" class="field-card__input">
                  <option
                    v-for="option in pricingDayTypeOptions"
                    :key="option.value"
                    :value="option.value"
                  >
                    {{ option.label }}
                  </option>
                </select>
              </label>

              <label>
                <span>Min guests</span>
                <input v-model="couponForm.minPeople" type="number" min="1" />
              </label>

              <label>
                <span>Min duration</span>
                <input v-model="couponForm.minDurationHours" type="number" min="1" />
              </label>

              <label>
                <span>Usage limit</span>
                <input v-model="couponForm.usageLimit" type="number" min="1" />
              </label>
            </div>

            <label class="checkbox-row">
              <input v-model="couponForm.active" type="checkbox" />
              <span>Active immediately</span>
            </label>

            <button class="button button--primary" type="submit">Create coupon</button>
          </form>

          <div class="admin-list">
            <article v-for="coupon in coupons" :key="coupon.id" class="admin-list__item admin-list__item--stack">
              <div>
                <p class="admin-list__title">{{ coupon.code }} - {{ coupon.name }}</p>
                <p class="admin-list__meta">{{ formatDiscount(coupon) }}</p>
                <p class="admin-list__meta">{{ formatDateRange(coupon.startDate, coupon.endDate) }}</p>
                <p class="admin-list__meta">{{ describeConstraints(coupon) }}</p>
                <p class="admin-list__meta">
                  Used {{ coupon.usedCount }}{{ coupon.usageLimit ? ` / ${coupon.usageLimit}` : '' }}
                </p>
              </div>

              <div class="admin-list__actions">
                <span class="status-pill" :class="{ 'status-pill--inactive': !coupon.active }">
                  {{ coupon.active ? 'Active' : 'Inactive' }}
                </span>
                <button class="button button--ghost" type="button" @click="toggleCoupon(coupon)">
                  {{ coupon.active ? 'Disable' : 'Enable' }}
                </button>
              </div>
            </article>
          </div>
        </article>
      </div>
    </template>
  </section>
</template>
