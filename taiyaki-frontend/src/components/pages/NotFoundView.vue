<script setup>
import InfoPage from '@/components/organisms/InfoPage.vue'
</script>

<template>
  <InfoPage
    title="404 - Page Not Found"
    subtitle="The page you are looking for does not exist, or you do not have permission to access it."
  >
    <router-link to="/" class="btn btn-primary">Back to home</router-link>
  </InfoPage>
</template>

<style scoped></style>
