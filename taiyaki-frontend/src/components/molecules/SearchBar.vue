<script setup>
defineProps({
  modelValue: {
    type: String,
    default: '',
  },
})

defineEmits(['update:modelValue'])
</script>

<template>
  <form class="d-flex justify-content-center w-100" role="search" @submit.prevent>
    <div class="input-group" style="max-width: 500px">
      <span class="input-group-text bg-white border-end-0 text-muted">
        <i class="bi bi-search fs-4"></i>
      </span>
      <input
        class="form-control border-start-0 ps-2"
        type="search"
        placeholder="Search for flavors..."
        aria-label="Search"
        :value="modelValue"
        @input="$emit('update:modelValue', $event.target.value)"
      />
    </div>
  </form>
</template>

<style scoped>
.input-group:focus-within {
  box-shadow: 0 0 0 0.25rem rgba(255, 255, 255, 0.25);
  border-radius: 0.375rem;
}

.input-group:focus-within .input-group-text,
.input-group:focus-within .form-control {
  border-color: #86b7fe;
}
</style>
