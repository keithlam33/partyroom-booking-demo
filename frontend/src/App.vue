<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { apiFetch } from './api';
import AuthGateway from './components/AuthGateway.vue';
import BookingLookupPage from './components/BookingLookupPage.vue';
import BookingPlanner from './components/BookingPlanner.vue';
import GallerySection from './components/GallerySection.vue';
import MemberCenter from './components/MemberCenter.vue';

const AUTH_STORAGE_KEY = 'woodenstudio-auth';
const DEFAULT_PAGE = 'booking';
const INSTAGRAM_URL =
  'https://www.instagram.com/wooden.studio_partyroom?igsh=MWMwaG05MXk5a2hxcg%3D%3D&utm_source=qr';

const labels = {
  brand: '\u6728\u7cfb\u6eab\u99a8\u6d3e\u5c0d\u623f',
  booking: '\u7acb\u5373\u9810\u7d04',
  about: '\u95dc\u65bc\u6211\u5011',
  lookup: '\u9810\u7d04\u67e5\u8a62',
  auth: '\u767b\u5165 / \u8a3b\u518a',
  dashboard: '\u5e33\u6236',
  logout: '\u767b\u51fa',
  loading: '\u6b63\u5728\u8f09\u5165\u5834\u5730\u8cc7\u6599...',
  aboutEyebrow: '\u95dc\u65bc Wooden Studio',
  aboutTitle:
    '\u6728\u7cfb\u6eab\u99a8\u98a8\u683c\u7684 party room\uff0c\u9069\u5408\u670b\u53cb\u805a\u6703\u3001\u6176\u751f\u3001\u60c5\u4fb6\u7d04\u6703\u8207\u5c0f\u578b\u6d3b\u52d5\u3002',
  aboutCopy:
    '\u5834\u5730\u5167\u8a2d\u6709\u591a\u7a2e\u5a1b\u6a02\u8a2d\u65bd\uff0c\u5305\u62ec board game\u3001PS4\u3001\u7368\u7acb\u6d17\u624b\u9593\u548c\u514d\u8cbb\u4efb\u73a9\u593e\u516c\u4ed4\u6a5f\uff0c\u9801\u9762\u4e0b\u65b9\u53ef\u4ee5\u76f4\u63a5\u770b\u5230\u5834\u5730\u74b0\u5883\u3002',
  instagramTitle: '\u6b61\u8fce\u5230 Instagram \u770b\u66f4\u591a\u5834\u5730\u76f8\u7247\u3001\u65e5\u5e38\u66f4\u65b0\u548c\u6d3b\u52d5\u8cc7\u8a0a\u3002',
  instagramCopy:
    '\u60f3\u770b\u66f4\u591a Wooden Studio \u74b0\u5883\u76f8\u3001\u4f48\u7f6e\u7d30\u7bc0\u548c\u6700\u65b0\u512a\u60e0\uff0c\u53ef\u4ee5\u76f4\u63a5\u6309\u4e0b Instagram \u9032\u5165\u6211\u5011\u7684 profile\u3002',
  instagramButton: 'Instagram Profile',
  factsOpen: '\u71df\u696d\u6642\u9593',
  factsDeposit: '\u8a02\u91d1',
  factsDepositNote: '\u78ba\u8a8d booking \u5f8c\u9700\u8981\u5148\u652f\u4ed8\u8a02\u91d1\u3002'
};

const room = ref(null);
const loading = ref(true);
const loadError = ref('');
const authState = ref(loadAuthState());
const currentPage = ref(resolvePage(typeof window === 'undefined' ? '' : window.location.hash));
const isAdminUser = computed(() => authState.value?.role === 'ADMIN');

const galleryItems = [
  {
    src: '/images/about-entertainment.jpg',
    alt: 'Wooden Studio 娛樂設施',
    title: '\u5a1b\u6a02\u8a2d\u65bd',
    caption:
      '\u5834\u5730\u4ee5\u6eab\u99a8\u5c45\u5bb6\u611f\u70ba\u4e3b\uff0c\u9069\u5408\u805a\u6703\u3001\u6176\u751f\u3001\u807d\u6b4c\u3001\u73a9\u904a\u6232\u548c\u8f15\u9b06\u76f8\u8655\u3002'
  },
  {
    src: '/images/about-board-games.jpg',
    alt: 'Wooden Studio board games',
    title: 'Board Games',
    caption:
      '\u5834\u5167\u63d0\u4f9b\u591a\u6b3e\u684c\u904a\uff0c\u9069\u5408\u4e00\u73ed\u670b\u53cb\u4e00\u9f4a\u73a9\uff0c\u4ee4\u805a\u6703\u66f4\u6709\u6c23\u6c1b\u3002'
  },
  {
    src: '/images/about-ps4.jpg',
    alt: 'Wooden Studio PS4',
    title: 'PS4 \u904a\u6232',
    fit: 'cover',
    position: 'center 82%',
    caption:
      '\u5834\u5730\u8a2d\u6709 PS4 \u5a1b\u6a02\uff0c\u9069\u5408\u60c5\u4fb6\u6216\u670b\u53cb\u5c0d\u6230\uff0c\u5c0f\u578b\u805a\u6703\u4e5f\u4e00\u6a23\u597d\u73a9\u3002'
  },
  {
    src: '/images/about-private-washroom.jpg',
    alt: 'Wooden Studio private washroom',
    title: '\u623f\u5167\u7368\u7acb\u6d17\u624b\u9593',
    caption:
      '\u5834\u5167\u8a2d\u6709\u7368\u7acb\u6d17\u624b\u9593\uff0c\u7121\u9700\u8207\u5916\u9762\u5171\u7528\uff0c\u4f7f\u7528\u8d77\u4e0a\u4f86\u66f4\u65b9\u4fbf\u3001\u66f4\u79c1\u96b1\u3002'
  },
  {
    src: '/images/about-claw-machine.jpg',
    alt: 'Wooden Studio claw machine',
    title: '\u593e\u516c\u4ed4\u6a5f\u514d\u8cbb\u4efb\u73a9',
    caption:
      '\u5834\u5167\u8a2d\u6709\u593e\u516c\u4ed4\u6a5f\uff0c\u53ef\u4ee5\u514d\u8cbb\u4efb\u73a9\uff0c\u589e\u52a0\u805a\u6703\u6a02\u8da3\uff0c\u6253\u5361\u4e5f\u66f4\u5438\u5f15\u3002'
  }
];

const aboutPriceLists = [
  {
    title: '2-3 \u4eba\u50f9\u76ee\u8868',
    src: '/images/pricing-2-3.jpg'
  },
  {
    title: '4 \u4eba\u6216\u4ee5\u4e0a\u50f9\u76ee\u8868',
    src: '/images/pricing-4-plus.jpg'
  }
];

const navItems = computed(() => {
  const baseItems = [
    { key: 'booking', label: isAdminUser.value ? '預約' : labels.booking },
    { key: 'about', label: labels.about },
    { key: 'lookup', label: labels.lookup }
  ];

  if (authState.value?.token) {
    baseItems.push({ key: 'member', label: isAdminUser.value ? '管理中心' : '帳戶中心' });
  } else {
    baseItems.push({ key: 'auth', label: labels.auth });
  }

  return baseItems;
});

const roomFacts = computed(() => {
  if (!room.value) {
    return [];
  }

  return [
    {
      label: labels.factsOpen,
      value: room.value.open24Hours ? '24 hours x 7 days' : formatHours(room.value),
      note: ''
    },
    {
      label: labels.factsDeposit,
      value: formatMoney(room.value.depositAmount),
      note: labels.factsDepositNote
    }
  ];
});

onMounted(async () => {
  if (typeof window !== 'undefined') {
    window.addEventListener('hashchange', syncPageFromHash);
  }

  try {
    room.value = await apiFetch('/api/room');
  } catch (error) {
    loadError.value = error.message;
  } finally {
    loading.value = false;
  }
});

onBeforeUnmount(() => {
  if (typeof window !== 'undefined') {
    window.removeEventListener('hashchange', syncPageFromHash);
  }
});

function resolvePage(hashValue) {
  const page = String(hashValue || '')
    .replace(/^#/, '')
    .trim()
    .toLowerCase();

  if (!['booking', 'about', 'lookup', 'auth', 'member'].includes(page)) {
    return DEFAULT_PAGE;
  }

  if (page === 'auth' && authState.value?.token) {
    return 'member';
  }

  return page;
}

function syncPageFromHash() {
  currentPage.value = resolvePage(window.location.hash);
}

function navigateTo(page) {
  currentPage.value = page;
  if (typeof window !== 'undefined') {
    window.location.hash = page;
  }
}

function handleAuthenticated(nextAuthState) {
  authState.value = nextAuthState;
  saveAuthState(nextAuthState);
  navigateTo('member');
}

function handleLogout() {
  authState.value = null;
  clearAuthState();
  navigateTo('booking');
}

function loadAuthState() {
  if (typeof window === 'undefined') {
    return null;
  }

  try {
    const raw = window.localStorage.getItem(AUTH_STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch (error) {
    return null;
  }
}

function saveAuthState(value) {
  if (typeof window !== 'undefined') {
    window.localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(value));
  }
}

function clearAuthState() {
  if (typeof window !== 'undefined') {
    window.localStorage.removeItem(AUTH_STORAGE_KEY);
  }
}

function formatMoney(value) {
  return new Intl.NumberFormat('en-HK', {
    style: 'currency',
    currency: 'HKD',
    maximumFractionDigits: 0
  }).format(Number(value || 0));
}

function formatHours(roomValue) {
  return `${String(roomValue.businessHoursStart || '').slice(0, 5)} - ${String(
    roomValue.businessHoursEnd || ''
  ).slice(0, 5)}`;
}
</script>

<template>
  <div class="page-shell">
    <div class="ambient ambient--left"></div>
    <div class="ambient ambient--right"></div>

    <header class="topbar topbar--fixed">
      <div class="topbar__inner">
        <button class="brand-link" type="button" @click="navigateTo('booking')">
          <span class="brand-link__eyebrow">Wooden Studio</span>
          <strong>{{ labels.brand }}</strong>
        </button>

        <nav class="topbar__nav">
          <button
            v-for="item in navItems"
            :key="item.key"
            class="topbar__link"
            :class="{ 'topbar__link--active': currentPage === item.key }"
            type="button"
            @click="navigateTo(item.key)"
          >
            {{ item.label }}
          </button>

          <button
            v-if="authState?.token"
            class="topbar__link topbar__link--ghost"
            type="button"
            @click="handleLogout"
          >
            {{ labels.logout }}
          </button>
        </nav>
      </div>
    </header>

    <main class="page-content page-content--with-nav">
      <section
        v-if="loading && (currentPage === 'booking' || currentPage === 'about')"
        class="status-card surface-card"
      >
        <p>{{ labels.loading }}</p>
      </section>

      <section
        v-else-if="loadError && (currentPage === 'booking' || currentPage === 'about')"
        class="status-card surface-card surface-card--error"
      >
        <p>{{ loadError }}</p>
      </section>

      <template v-if="currentPage === 'booking'">
        <BookingPlanner v-if="room" :room="room" :auth-state="authState" />
      </template>

      <template v-else-if="currentPage === 'about'">
        <section class="content-grid">
          <article class="surface-card page-card">
            <div class="section-heading">
              <div>
                <p class="eyebrow">{{ labels.aboutEyebrow }}</p>
                <h2>{{ labels.aboutTitle }}</h2>
              </div>
              <p class="section-copy">{{ labels.aboutCopy }}</p>
            </div>

            <div class="social-highlight">
              <div>
                <p class="eyebrow">Instagram</p>
                <h3>{{ labels.instagramTitle }}</h3>
                <p class="section-copy">{{ labels.instagramCopy }}</p>
              </div>

              <a
                class="instagram-link"
                :href="INSTAGRAM_URL"
                target="_blank"
                rel="noreferrer"
                aria-label="Open Wooden Studio Instagram profile"
              >
                <span class="instagram-link__icon" aria-hidden="true">
                  <svg viewBox="0 0 24 24" role="img" focusable="false">
                    <path
                      fill="currentColor"
                      d="M7.75 2h8.5A5.75 5.75 0 0 1 22 7.75v8.5A5.75 5.75 0 0 1 16.25 22h-8.5A5.75 5.75 0 0 1 2 16.25v-8.5A5.75 5.75 0 0 1 7.75 2Zm0 1.8A3.95 3.95 0 0 0 3.8 7.75v8.5a3.95 3.95 0 0 0 3.95 3.95h8.5a3.95 3.95 0 0 0 3.95-3.95v-8.5a3.95 3.95 0 0 0-3.95-3.95h-8.5Zm4.25 3.1a5.1 5.1 0 1 1 0 10.2 5.1 5.1 0 0 1 0-10.2Zm0 1.8a3.3 3.3 0 1 0 0 6.6 3.3 3.3 0 0 0 0-6.6Zm5.35-2.14a1.2 1.2 0 1 1 0 2.4 1.2 1.2 0 0 1 0-2.4Z"
                    />
                  </svg>
                </span>
                <span class="instagram-link__text">
                  <strong>{{ labels.instagramButton }}</strong>
                  <small>@wooden.studio_partyroom</small>
                </span>
              </a>
            </div>
          </article>
        </section>

        <GallerySection :items="galleryItems" />

        <section v-if="room" class="facts-grid">
          <article v-for="fact in roomFacts" :key="fact.label" class="fact-card surface-card">
            <p class="fact-card__label">{{ fact.label }}</p>
            <h3>{{ fact.value }}</h3>
            <p v-if="fact.note">{{ fact.note }}</p>
          </article>

          <article
            v-for="priceList in aboutPriceLists"
            :key="priceList.title"
            class="fact-card surface-card about-price-list-card"
          >
            <p class="fact-card__label">價目表</p>
            <h3 class="about-price-list-card__title">{{ priceList.title }}</h3>
            <a class="about-price-list-card__link" :href="priceList.src" target="_blank" rel="noreferrer">
              <img class="about-price-list-card__image" :src="priceList.src" :alt="priceList.title" />
              <span class="price-list-card__cta">按圖可開大查看</span>
            </a>
          </article>
        </section>
      </template>

      <BookingLookupPage v-else-if="currentPage === 'lookup'" />

      <AuthGateway
        v-else-if="currentPage === 'auth'"
        :auth-state="authState"
        @authenticated="handleAuthenticated"
        @logout="handleLogout"
        @navigate="navigateTo"
      />

      <MemberCenter
        v-else-if="currentPage === 'member'"
        :token="authState?.token || ''"
        :auth-state="authState"
        @logout="handleLogout"
      />
    </main>
  </div>
</template>
