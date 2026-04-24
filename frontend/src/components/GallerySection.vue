<script setup>
import { ref } from 'vue';

defineProps({
  items: {
    type: Array,
    default: () => []
  }
});

const brokenIndexes = ref(new Set());

function isBroken(index) {
  return brokenIndexes.value.has(index);
}

function markBroken(index) {
  const next = new Set(brokenIndexes.value);
  next.add(index);
  brokenIndexes.value = next;
}
</script>

<template>
  <section class="gallery-section">
    <div class="section-heading">
      <div>
        <p class="eyebrow">場地相片</p>
        <h2>Wooden Studio 場地環境</h2>
      </div>
    </div>

    <div class="gallery-grid">
      <article v-for="(item, index) in items" :key="item.title" class="gallery-card surface-card">
        <div class="gallery-card__media">
          <img
            v-if="!isBroken(index)"
            :src="item.src"
            :alt="item.alt"
            :style="{
              objectFit: item.fit || 'cover',
              objectPosition: item.position || 'center center'
            }"
            loading="lazy"
            @error="markBroken(index)"
          />
          <div v-else class="gallery-card__fallback">
            <span>{{ item.title }}</span>
          </div>
        </div>

        <div class="gallery-card__content">
          <h3>{{ item.title }}</h3>
          <p>{{ item.caption }}</p>
        </div>
      </article>
    </div>
  </section>
</template>
