<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue';
import { apiFetch, authorizedFetch } from '../api';

const props = defineProps({
  room: {
    type: Object,
    default: null
  },
  authState: {
    type: Object,
    default: null
  }
});

const MIN_GUESTS = 2;
const MAX_DURATION_HOURS = 12;
const weekdayLabels = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
const startTimeOptions = Array.from({ length: 48 }, (_, index) => {
  const hours = Math.floor(index / 2);
  const minutes = index % 2 === 0 ? '00' : '30';
  return `${String(hours).padStart(2, '0')}:${minutes}`;
});

const selectedDate = ref('');
const selectedStartTime = ref('');
const selectedDuration = ref(null);
const guestCount = ref(MIN_GUESTS);

const pricingCatalog = ref(null);
const pricingLoading = ref(false);
const pricingError = ref('');

const availability = ref(null);
const availabilityLoading = ref(false);
const availabilityError = ref('');

const quote = ref(null);
const quoteLoading = ref(false);
const quoteError = ref('');

const detailsUnlocked = ref(false);
const bookingLoading = ref(false);
const bookingError = ref('');
const bookingSuccess = ref(null);
const bookingCancelLoading = ref(false);
const bookingCancelError = ref('');
const bookingCancelSuccess = ref('');

const paymentProofFile = ref(null);
const paymentUploadLoading = ref(false);
const paymentUploadError = ref('');
const paymentUploadSuccess = ref(null);

const form = ref({
  customerName: '',
  email: props.authState?.email || '',
  phoneNumber: '',
  adminNote: ''
});

let availabilityRequestToken = 0;
let pricingRequestToken = 0;
let quoteRequestToken = 0;
let quoteTimer = null;

const maxCapacity = computed(() => props.room?.maxCapacity || 30);
const slotMinutes = computed(() => availability.value?.slotMinutes || 30);
const packageList = computed(() => pricingCatalog.value?.packages || []);
const blockedSlotSet = computed(
  () => new Set((availability.value?.blockedSlots || []).map((slot) => normalizeDateTimeKey(slot)))
);
const pendingSlotSet = computed(
  () => new Set((availability.value?.pendingSlots || []).map((slot) => normalizeDateTimeKey(slot)))
);
const confirmedSlotSet = computed(
  () => new Set((availability.value?.confirmedSlots || []).map((slot) => normalizeDateTimeKey(slot)))
);
const hasGuestCount = computed(() => Number.isInteger(guestCount.value) && guestCount.value >= MIN_GUESTS);
const isAdminUser = computed(() => props.authState?.role === 'ADMIN');
const pageEyebrow = computed(() => (isAdminUser.value ? '預約' : '立即預約'));
const pageTitle = computed(() =>
  isAdminUser.value
    ? '管理預約前，可以在這裡測試日期、時間、人數和即時報價。'
    : '先選擇日期、開始時間、時數與人數，再填入聯絡資料。'
);
const dateLabel = computed(() => formatDateLabel(selectedDate.value));
const pricingDayTypeLabel = computed(() => {
  const type = pricingCatalog.value?.pricingDayType;
  if (!type) {
    return '';
  }
  return type === 'HOLIDAY' ? '假日 / 特別日子價格' : '平日價格';
});
const selectedPriceListImage = computed(() =>
  hasGuestCount.value && guestCount.value >= 4
    ? '/images/pricing-4-plus.jpg'
    : '/images/pricing-2-3.jpg'
);
const selectedPriceListLabel = computed(() =>
  hasGuestCount.value && guestCount.value >= 4 ? '4 位或以上價目表' : '2-3 位價目表'
);
const timeChoices = computed(() =>
  startTimeOptions.map((value) => ({
    value,
    available: isStartTimeSelectable(value),
    state: getStartTimeState(value)
  }))
);
const availablePackages = computed(() => {
  if (!selectedDate.value || !selectedStartTime.value || !hasGuestCount.value || !pricingCatalog.value) {
    return [];
  }

  const matched = packageList.value
    .filter((item) => matchesStartWindow(selectedStartTime.value, item.windowStart, item.windowEnd))
    .filter((item) => item.durationHours <= MAX_DURATION_HOURS)
    .filter((item) => isDurationSlotAvailable(item.durationHours))
    .sort((left, right) => left.durationHours - right.durationHours);

  const uniquePackages = [];
  const seenDurations = new Set();
  for (const item of matched) {
    if (seenDurations.has(item.durationHours)) {
      continue;
    }
    seenDurations.add(item.durationHours);
    uniquePackages.push(item);
  }
  return uniquePackages;
});
const selectedPackage = computed(() =>
  availablePackages.value.find((item) => item.durationHours === selectedDuration.value) || null
);
const selectedStartDateTimeKey = computed(() => {
  if (!selectedDate.value || !selectedStartTime.value) {
    return '';
  }
  return buildDateTimeKey(selectedDate.value, selectedStartTime.value);
});
const selectedEndDateTimeKey = computed(() => {
  if (!selectedDate.value || !selectedStartTime.value || !selectedDuration.value) {
    return '';
  }
  return addMinutesToDateTimeKey(selectedDate.value, selectedStartTime.value, selectedDuration.value * 60);
});
const selectedTimeRangeLabel = computed(() => {
  if (!selectedStartDateTimeKey.value || !selectedEndDateTimeKey.value) {
    return '請先選擇日期、開始時間與時數';
  }

  const endTime = selectedEndDateTimeKey.value.slice(11, 16);
  if (selectedEndDateTimeKey.value.slice(0, 10) === selectedDate.value) {
    return `${selectedStartTime.value} - ${endTime}`;
  }
  return `${selectedStartTime.value} - 翌日 ${endTime}`;
});
const canRequestQuote = computed(() =>
  Boolean(selectedDate.value && selectedStartTime.value && selectedDuration.value && hasGuestCount.value)
);
const canProceed = computed(() => canRequestQuote.value && Boolean(quote.value));
const activePricing = computed(() => {
  if (quote.value) {
    return {
      discountedTotalPrice: Number(quote.value.estimatedTotalPrice || 0),
      discountedPricePerPerson: Number(quote.value.pricePerPerson || 0),
      promotionName: quote.value.promotionName
    };
  }

  if (selectedPackage.value) {
    return {
      discountedTotalPrice: Number(selectedPackage.value.discountedTotalPrice || 0),
      discountedPricePerPerson: Number(selectedPackage.value.discountedPricePerPerson || 0),
      promotionName: selectedPackage.value.promotionName
    };
  }

  return null;
});
const selectedPackageSummaryLine = computed(() => {
  const pricing = activePricing.value;
  if (!pricing || !selectedDuration.value || !hasGuestCount.value) {
    return '';
  }
  return `已選 ${selectedDuration.value} 小時方案，人數 ${guestCount.value} 位，每位 ${formatMoney(pricing.discountedPricePerPerson)}`;
});
const totalDueSummary = computed(() => {
  const pricing = activePricing.value;
  const depositAmount = Number(props.room?.depositAmount || 0);
  const bookingAmount = Number(pricing?.discountedTotalPrice || 0);

  return {
    show: Boolean(pricing && selectedDuration.value && hasGuestCount.value),
    bookingAmountLabel: pricing ? formatMoney(bookingAmount) : '--',
    depositLabel: formatMoney(depositAmount),
    totalDueLabel: pricing ? formatMoney(bookingAmount + depositAmount) : '--'
  };
});

watch(
  () => props.authState?.email,
  (email) => {
    if (email && !bookingSuccess.value) {
      form.value.email = email;
    }
  },
  { immediate: true }
);

watch(selectedDate, async (newDate) => {
  resetAfterSelectionChange(true);

  if (!newDate || !hasGuestCount.value) {
    availability.value = null;
    pricingCatalog.value = null;
    availabilityError.value = '';
    pricingError.value = '';
    return;
  }

  await Promise.all([loadAvailability(newDate), loadPricingCatalog(newDate)]);
});

watch(guestCount, async () => {
  resetAfterSelectionChange(false);

  if (selectedDate.value && hasGuestCount.value) {
    await Promise.all([loadAvailability(selectedDate.value), loadPricingCatalog(selectedDate.value)]);
  } else {
    availability.value = null;
    pricingCatalog.value = null;
    availabilityError.value = '';
    pricingError.value = '';
  }
});

watch([selectedStartTime, availablePackages], () => {
  if (!selectedDuration.value) {
    return;
  }
  if (!availablePackages.value.some((item) => item.durationHours === selectedDuration.value)) {
    selectedDuration.value = null;
  }
});

watch([selectedDate, selectedStartTime, selectedDuration, guestCount], () => {
  detailsUnlocked.value = false;
  bookingError.value = '';
  paymentUploadError.value = '';
  paymentUploadSuccess.value = null;
  queueQuoteRefresh();
});

onBeforeUnmount(() => {
  if (quoteTimer) {
    clearTimeout(quoteTimer);
  }
});

function resetAfterSelectionChange(clearSuccessState) {
  selectedDuration.value = null;
  quote.value = null;
  quoteError.value = '';
  detailsUnlocked.value = false;
  bookingError.value = '';

  if (clearSuccessState) {
    selectedStartTime.value = '';
    bookingSuccess.value = null;
    paymentProofFile.value = null;
    paymentUploadError.value = '';
    paymentUploadSuccess.value = null;
  }
}

function incrementGuests() {
  guestCount.value = guestCount.value == null ? MIN_GUESTS : clampGuestCount(guestCount.value + 1);
}

function decrementGuests() {
  if (guestCount.value == null) {
    guestCount.value = MIN_GUESTS;
    return;
  }
  guestCount.value = clampGuestCount(Math.max(MIN_GUESTS, guestCount.value - 1));
}

function clampGuestCount(value) {
  const parsed = Number(value);
  if (Number.isNaN(parsed)) {
    return null;
  }
  return Math.max(MIN_GUESTS, Math.min(maxCapacity.value, Math.round(parsed)));
}

function handleGuestInput(event) {
  const raw = String(event.target.value || '').trim();
  if (!raw) {
    guestCount.value = null;
    return;
  }
  guestCount.value = clampGuestCount(raw);
}

async function loadAvailability(date) {
  const requestToken = ++availabilityRequestToken;
  availabilityLoading.value = true;
  availabilityError.value = '';

  try {
    const response = await apiFetch(`/api/availability?date=${date}`);
    if (requestToken === availabilityRequestToken) {
      availability.value = response;
    }
  } catch (error) {
    if (requestToken === availabilityRequestToken) {
      availability.value = null;
      availabilityError.value = error.message;
    }
  } finally {
    if (requestToken === availabilityRequestToken) {
      availabilityLoading.value = false;
    }
  }
}

async function loadPricingCatalog(date) {
  if (!hasGuestCount.value) {
    pricingCatalog.value = null;
    pricingError.value = '';
    return;
  }

  const requestToken = ++pricingRequestToken;
  pricingLoading.value = true;
  pricingError.value = '';

  try {
    const params = new URLSearchParams({
      date,
      numberOfPeople: String(guestCount.value)
    });

    const response = await apiFetch(`/api/pricing/catalog?${params.toString()}`);
    if (requestToken === pricingRequestToken) {
      pricingCatalog.value = response;
    }
  } catch (error) {
    if (requestToken === pricingRequestToken) {
      pricingCatalog.value = null;
      pricingError.value = error.message;
    }
  } finally {
    if (requestToken === pricingRequestToken) {
      pricingLoading.value = false;
    }
  }
}

function queueQuoteRefresh() {
  if (quoteTimer) {
    clearTimeout(quoteTimer);
  }

  quote.value = null;
  quoteError.value = '';

  if (!canRequestQuote.value) {
    quoteLoading.value = false;
    return;
  }

  quoteTimer = setTimeout(() => {
    fetchQuote();
  }, 220);
}

async function fetchQuote() {
  const requestToken = ++quoteRequestToken;
  quoteLoading.value = true;

  try {
    const requestBody = JSON.stringify({
      date: selectedDate.value,
      startTime: selectedStartTime.value,
      durationHours: selectedDuration.value,
      numberOfPeople: guestCount.value
    });

    const response = props.authState?.token
      ? await authorizedFetch('/api/bookings/quote', props.authState.token, {
          method: 'POST',
          body: requestBody
        })
      : await apiFetch('/api/bookings/quote', {
          method: 'POST',
          body: requestBody
        });

    if (requestToken === quoteRequestToken) {
      quote.value = response;
    }
  } catch (error) {
    if (requestToken === quoteRequestToken) {
      quoteError.value = error.message;
    }
  } finally {
    if (requestToken === quoteRequestToken) {
      quoteLoading.value = false;
    }
  }
}

function isStartTimeSelectable(startTime) {
  if (!selectedDate.value || !hasGuestCount.value) {
    return false;
  }
  const slotKey = buildDateTimeKey(selectedDate.value, startTime);
  return !blockedSlotSet.value.has(slotKey) && isFutureDateTimeKey(slotKey);
}

function getStartTimeState(startTime) {
  if (!selectedDate.value || !hasGuestCount.value) {
    return 'disabled';
  }

  const slotKey = buildDateTimeKey(selectedDate.value, startTime);
  if (!isFutureDateTimeKey(slotKey)) {
    return 'disabled';
  }
  if (confirmedSlotSet.value.has(slotKey)) {
    return 'confirmed';
  }
  if (pendingSlotSet.value.has(slotKey)) {
    return 'pending';
  }
  return 'available';
}

function matchesStartWindow(startTime, windowStart, windowEnd) {
  const startMinutes = toMinutes(startTime);
  return startMinutes >= toMinutes(normalizeTime(windowStart))
    && startMinutes <= toMinutes(normalizeTime(windowEnd));
}

function isDurationSlotAvailable(durationHours) {
  const blocksNeeded = (durationHours * 60) / slotMinutes.value;
  for (let index = 0; index < blocksNeeded; index += 1) {
    const slotKey = addMinutesToDateTimeKey(
      selectedDate.value,
      selectedStartTime.value,
      index * slotMinutes.value
    );
    if (blockedSlotSet.value.has(slotKey)) {
      return false;
    }
  }
  return true;
}

function unlockDetails() {
  if (canProceed.value) {
    detailsUnlocked.value = true;
  }
}

async function submitBooking() {
  if (!quote.value) {
    return;
  }

  bookingLoading.value = true;
  bookingError.value = '';
  bookingCancelError.value = '';
  bookingCancelSuccess.value = '';
  paymentUploadError.value = '';
  paymentUploadSuccess.value = null;

  const payload = {
    customerName: form.value.customerName.trim(),
    email: form.value.email.trim(),
    phoneNumber: form.value.phoneNumber.trim() || null,
    numberOfPeople: guestCount.value,
    startTime: quote.value.startTime,
    endTime: quote.value.endTime
  };

  try {
    const requestPath = isAdminUser.value ? '/api/admin/bookings' : '/api/bookings';
    const requestPayload = isAdminUser.value
      ? {
          ...payload,
          adminNote: form.value.adminNote.trim() || null
        }
      : payload;
    const response =
      props.authState?.token
        ? await authorizedFetch(requestPath, props.authState.token, {
            method: 'POST',
            body: JSON.stringify(requestPayload)
          })
        : await apiFetch(requestPath, {
            method: 'POST',
            body: JSON.stringify(requestPayload)
          });

    bookingSuccess.value = response;
    detailsUnlocked.value = false;
    form.value = {
      customerName: '',
      email: props.authState?.email || '',
      phoneNumber: '',
      adminNote: ''
    };
    selectedStartTime.value = '';
    selectedDuration.value = null;
    quote.value = null;
    await Promise.all([loadAvailability(selectedDate.value), loadPricingCatalog(selectedDate.value)]);
  } catch (error) {
    bookingError.value = error.message;
  } finally {
    bookingLoading.value = false;
  }
}

async function cancelBookingSuccess() {
  if (!bookingSuccess.value?.publicReference) {
    bookingCancelError.value = 'Booking reference is missing.';
    return;
  }

  if (typeof window !== 'undefined' && !window.confirm('Cancel this booking?')) {
    return;
  }

  bookingCancelLoading.value = true;
  bookingCancelError.value = '';
  bookingCancelSuccess.value = '';

  try {
    const response = await apiFetch(
      `/api/bookings/reference/${bookingSuccess.value.publicReference}/cancel`,
      {
        method: 'PATCH'
      }
    );
    bookingSuccess.value = response;
    bookingCancelSuccess.value = 'Booking cancelled.';
    await Promise.all([loadAvailability(selectedDate.value), loadPricingCatalog(selectedDate.value)]);
  } catch (error) {
    bookingCancelError.value = error.message;
  } finally {
    bookingCancelLoading.value = false;
  }
}

function handlePaymentProofChange(event) {
  const [file] = event.target.files || [];
  paymentProofFile.value = file || null;
}

async function uploadPaymentProof() {
  if (!bookingSuccess.value?.publicReference) {
    paymentUploadError.value = '找不到 booking reference，請先完成預約。';
    return;
  }
  if (!paymentProofFile.value) {
    paymentUploadError.value = '請先選擇付款截圖或 PDF。';
    return;
  }

  const formData = new FormData();
  formData.append('proof', paymentProofFile.value);

  paymentUploadLoading.value = true;
  paymentUploadError.value = '';
  paymentUploadSuccess.value = null;

  try {
    const response = await apiFetch(
      `/api/bookings/reference/${bookingSuccess.value.publicReference}/payment-proof`,
      {
        method: 'POST',
        body: formData
      }
    );
    paymentUploadSuccess.value = response;
    paymentProofFile.value = null;
    bookingSuccess.value = {
      ...bookingSuccess.value,
      paymentDeadline: null
    };
  } catch (error) {
    paymentUploadError.value = error.message;
  } finally {
    paymentUploadLoading.value = false;
  }
}

function getTodayString() {
  const now = new Date();
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
}

function pad(value) {
  return String(value).padStart(2, '0');
}

function normalizeTime(value) {
  return String(value || '').slice(0, 5);
}

function normalizeDateTimeKey(value) {
  return String(value || '').replace(' ', 'T').slice(0, 16);
}

function toMinutes(value) {
  const [hours, minutes] = String(value || '00:00').slice(0, 5).split(':').map(Number);
  return hours * 60 + minutes;
}

function buildDateObject(dateValue, timeValue, minutesToAdd = 0) {
  const [year, month, day] = dateValue.split('-').map(Number);
  const [hours, minutes] = timeValue.split(':').map(Number);
  return new Date(year, month - 1, day, hours, minutes + minutesToAdd, 0, 0);
}

function formatDateTimeKey(dateObject) {
  return `${dateObject.getFullYear()}-${pad(dateObject.getMonth() + 1)}-${pad(dateObject.getDate())}T${pad(dateObject.getHours())}:${pad(dateObject.getMinutes())}`;
}

function buildDateTimeKey(dateValue, timeValue) {
  return formatDateTimeKey(buildDateObject(dateValue, timeValue));
}

function addMinutesToDateTimeKey(dateValue, timeValue, minutesToAdd) {
  return formatDateTimeKey(buildDateObject(dateValue, timeValue, minutesToAdd));
}

function isFutureDateTimeKey(dateTimeKey) {
  return new Date(`${dateTimeKey}:00`).getTime() > Date.now();
}

function formatMoney(value) {
  return new Intl.NumberFormat('en-HK', {
    style: 'currency',
    currency: 'HKD',
    maximumFractionDigits: 0
  }).format(Number(value || 0));
}

function formatDateLabel(value) {
  if (!value) {
    return '--';
  }

  const dateObject = new Date(`${value}T00:00:00`);
  return `${dateObject.getDate()}/${dateObject.getMonth() + 1}/${dateObject.getFullYear()} ${weekdayLabels[dateObject.getDay()]}`;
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
</script>

<template>
  <section class="booking-page-grid booking-page-grid--single">
    <div class="planner-main surface-card">
      <div class="section-heading">
        <div>
          <p class="eyebrow">{{ pageEyebrow }}</p>
          <h2>{{ pageTitle }}</h2>
        </div>
      </div>

      <div class="planner-panel">
        <div class="planner-step">
          <div class="planner-step__header">
            <span>Step 1</span>
            <h3>先選擇人數、日期、開始時間與時數</h3>
          </div>

          <div class="planner-controls">
            <label class="field-card">
              <span class="field-card__label">人數</span>
              <div class="guest-picker">
                <button type="button" class="guest-picker__button" @click="decrementGuests">-</button>
                <input
                  class="guest-picker__input"
                  type="number"
                  :min="MIN_GUESTS"
                  :max="maxCapacity"
                  :value="guestCount ?? MIN_GUESTS"
                  placeholder="輸入人數"
                  @input="handleGuestInput"
                />
                <button type="button" class="guest-picker__button" @click="incrementGuests">+</button>
              </div>
              <small>至少 2 位，最多 {{ maxCapacity }} 位。</small>
            </label>

            <label class="field-card">
              <span class="field-card__label">日期</span>
              <input
                v-model="selectedDate"
                class="field-card__input"
                type="date"
                :min="getTodayString()"
              />
              <small>選好日期後，下面會顯示可選開始時間與時數。</small>
            </label>
          </div>

          <div v-if="selectedDate" class="date-chip-row">
            <span class="date-chip">{{ dateLabel }}</span>
            <span v-if="pricingDayTypeLabel" class="date-chip date-chip--secondary">
              {{ pricingDayTypeLabel }}
            </span>
          </div>

          <div class="planner-controls planner-controls--time">
            <div class="planner-stack">
              <div class="field-card">
                <span class="field-card__label">開始時間</span>
                <div v-if="!selectedDate || !hasGuestCount" class="helper-text">請先選擇人數和日期。</div>
                <div v-else class="time-slot-grid">
                  <button
                    v-for="option in timeChoices"
                    :key="option.value"
                    type="button"
                    class="time-slot-button"
                    :class="{
                      'time-slot-button--active': selectedStartTime === option.value,
                      'time-slot-button--blocked': option.state === 'confirmed',
                      'time-slot-button--pending': option.state === 'pending',
                      'time-slot-button--disabled': option.state === 'disabled'
                    }"
                    :aria-disabled="!option.available"
                    @click="option.available && (selectedStartTime = option.value)"
                  >
                    {{ option.value }}
                  </button>
                </div>
                <small>不可預約或已被預約的開始時間會以紅色顯示。</small>
              </div>

              <div class="field-card">
                <span class="field-card__label">時數</span>
                <div v-if="!hasGuestCount || !selectedDate" class="helper-text">請先選擇人數和日期。</div>
                <div v-else-if="!selectedStartTime" class="helper-text">請先選擇開始時間。</div>
                <div v-else-if="pricingLoading" class="helper-text">正在讀取時數方案...</div>
                <div v-else-if="availablePackages.length" class="duration-grid duration-grid--wide">
                  <button
                    v-for="item in availablePackages"
                    :key="item.durationHours"
                    type="button"
                    class="duration-button"
                    :class="{ 'duration-button--active': selectedDuration === item.durationHours }"
                    @click="selectedDuration = item.durationHours"
                  >
                    {{ item.durationHours }} 小時
                  </button>
                </div>
                <div v-else-if="selectedStartTime" class="helper-text">
                  這個開始時間目前沒有可用時數方案，請改選另一個開始時間。
                </div>
                <small>最低消費 4 小時起跳。加鐘會按現有價目規則計算。</small>
              </div>
            </div>

            <div class="field-card booking-price-list-card">
              <div>
                <span class="field-card__label">價目表</span>
                <p class="booking-price-list-card__title">{{ selectedPriceListLabel }}</p>
              </div>
              <a
                class="booking-price-list-card__link"
                :href="selectedPriceListImage"
                target="_blank"
                rel="noreferrer"
              >
                <img
                  class="booking-price-list-card__image"
                  :src="selectedPriceListImage"
                  :alt="selectedPriceListLabel"
                />
                <span class="booking-price-list-card__cta">按這裡可開大圖查看</span>
              </a>
            </div>
          </div>

          <div class="time-slot-legend">
            <span class="time-slot-legend__item">
              <span class="time-slot-legend__swatch"></span>
              可選時段
            </span>
            <span class="time-slot-legend__item">
              <span class="time-slot-legend__swatch time-slot-legend__swatch--pending"></span>
              灰色為待確認，付款失敗後可能重新開放
            </span>
            <span class="time-slot-legend__item">
              <span class="time-slot-legend__swatch time-slot-legend__swatch--confirmed"></span>
              紅色為已確認，不可預約
            </span>
          </div>

          <div class="selection-preview">
            <p class="selection-preview__label">已選時段</p>
            <h3 class="selection-preview__time">{{ selectedTimeRangeLabel }}</h3>
            <p class="selection-preview__note">
              {{ selectedPackageSummaryLine || '請先選擇日期、開始時間、時數和人數。' }}
            </p>

            <div v-if="totalDueSummary.show" class="selection-preview__summary">
              <p>
                總價：{{ totalDueSummary.totalDueLabel }}
                （{{ totalDueSummary.bookingAmountLabel }} + 訂金 {{ totalDueSummary.depositLabel }}）
              </p>
              <p class="helper-text">訂金會在返還場地 24 小時內退回。</p>
            </div>
            <div v-else class="selection-preview__summary">
              <p class="helper-text">完成時間與人數選擇後，系統會顯示總價與訂金。</p>
            </div>
          </div>

          <div v-if="availabilityLoading" class="inline-status">正在讀取可預約時段...</div>
          <div v-if="availabilityError" class="inline-status inline-status--error">{{ availabilityError }}</div>
          <div v-if="pricingError" class="inline-status inline-status--error">{{ pricingError }}</div>
          <div v-if="quoteError" class="inline-status inline-status--error">{{ quoteError }}</div>

          <button class="button button--primary" :disabled="!canProceed || quoteLoading" type="button" @click="unlockDetails">
            {{ quoteLoading ? '正在計算報價...' : '預約' }}
          </button>
        </div>

        <div v-if="detailsUnlocked" class="planner-step planner-step--details">
          <div class="planner-step__header">
            <span>Step 2</span>
            <h3>填寫聯絡資料</h3>
          </div>

          <form class="details-form" @submit.prevent="submitBooking">
            <label>
              <span>姓名 *</span>
              <input v-model="form.customerName" type="text" required />
            </label>
            <label>
              <span>Email *</span>
              <input v-model="form.email" type="email" required />
            </label>
            <label>
              <span>電話</span>
              <input v-model="form.phoneNumber" type="tel" placeholder="可留空" />
            </label>
            <label v-if="isAdminUser">
              <span>Admin note</span>
              <textarea v-model="form.adminNote" rows="3" placeholder="例如：IG 客人、電話確認、Walk-in"></textarea>
            </label>

            <button class="button button--primary" :disabled="bookingLoading" type="submit">
              {{ bookingLoading ? '正在建立 booking...' : '提交 booking' }}
            </button>
            <p v-if="bookingError" class="inline-status inline-status--error">{{ bookingError }}</p>
          </form>
        </div>

        <section v-if="bookingSuccess" class="success-panel">
          <p class="eyebrow">已建立 booking</p>
          <h3>{{ bookingSuccess.publicReference }}</h3>
          <p class="helper-text">Register later with the same email and this booking will show in Member Center.</p>
          <p v-if="bookingSuccess.paymentDeadline">付款限期：{{ formatDateTime(bookingSuccess.paymentDeadline) }}</p>
          <p v-else-if="isAdminUser">Admin 已直接確認此預約。</p>
          <p v-else>已提交付款證明，等待店主確認。</p>
          <p>
            已訂時段：{{ formatDateTime(bookingSuccess.startTime) }} -
            {{ formatDateTime(bookingSuccess.endTime) }}
          </p>
          <p v-if="isAdminUser && bookingSuccess.adminNote" class="booking-record-card__meta">
            Admin note：{{ bookingSuccess.adminNote }}
          </p>

          <div v-if="!isAdminUser && bookingSuccess.status === 'PENDING_REVIEW'" class="success-panel__actions">
            <button class="button button--ghost" :disabled="bookingCancelLoading" type="button" @click="cancelBookingSuccess">
              {{ bookingCancelLoading ? 'Cancelling...' : 'Cancel booking' }}
            </button>
          </div>
          <p v-if="bookingCancelError" class="inline-status inline-status--error">{{ bookingCancelError }}</p>
          <p v-if="bookingCancelSuccess" class="inline-status inline-status--success">{{ bookingCancelSuccess }}</p>

          <div v-if="!isAdminUser" class="payment-proof-panel">
            <p class="helper-text">請上傳 PayMe 付款截圖。</p>
            <p class="helper-text">接受 jpg / png / pdf。</p>
            <label>
              <span>上傳付款截圖</span>
              <input type="file" accept="image/*,.pdf" @change="handlePaymentProofChange" />
            </label>
            <button class="button button--ghost" :disabled="paymentUploadLoading" type="button" @click="uploadPaymentProof">
              {{ paymentUploadLoading ? '正在上傳...' : '上傳付款證明' }}
            </button>
            <p v-if="paymentUploadError" class="inline-status inline-status--error">{{ paymentUploadError }}</p>
            <p v-if="paymentUploadSuccess" class="inline-status inline-status--success">
              付款證明已上傳，提交時間：{{ formatDateTime(paymentUploadSuccess.submittedAt) }}
            </p>
          </div>
        </section>
      </div>
    </div>
  </section>
</template>
