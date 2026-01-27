<script setup>
import InfoContentBox from '@/components/molecules/InfoContentBox.vue'
</script>

<template>
  <InfoContentBox
    title="404 - Page Not Found"
    subtitle="The page you are looking for does not exist, or you do not have permission to access it."
  >
    <router-link to="/" class="btn btn-primary">Back to home</router-link>
  </InfoContentBox>
</template>

<style scoped></style>
