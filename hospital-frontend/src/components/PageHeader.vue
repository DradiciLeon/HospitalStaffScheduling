<!-- [Comun] titlul mare si subtitlul de pe fiecare ecran -->
<template>
  <!-- Antetul fiecarei pagini: titlu, o propozitie care spune ce se face aici, si optional butoane -->
  <header class="page-header">
    <div>
      <h1 class="page-title">{{ title }}</h1>
      <p v-if="subtitle" class="page-subtitle">{{ subtitle }}</p>
    </div>
    <div class="page-actions">
      <slot />
    </div>
  </header>
</template>

<script>
export default {
  name: 'PageHeader',

  props: {
    title: { type: String, required: true },
    subtitle: { type: String, default: '' }
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin: 8px 0 24px;
}

.page-title {
  font-size: 1.85rem;
  font-weight: 700;
  letter-spacing: -0.015em;
  line-height: 1.15;
}

.page-subtitle {
  margin-top: 6px;
  max-width: 62ch;
  color: var(--muted);
  line-height: 1.5;
}
</style>
