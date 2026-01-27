<template>
  <div class="row g-4">
    <!-- Product Image -->
    <div class="col-lg-5">
      <div class="card border-0 shadow-sm">
        <img
          :src="productImageUrl"
          :alt="product.name"
          class="card-img-top product-detail-image"
          @error="handleImageError"
        />
      </div>
    </div>

    <!-- Product Info -->
    <div class="col-lg-7">
      <div class="card border-0 shadow-sm h-100">
        <div class="card-body">
          <h1 class="h3 mb-3">{{ product.name }}</h1>

          <div class="mb-3">
            <span class="badge bg-info-subtle text-info fs-6">
              {{ product.flavour }}
            </span>
          </div>

          <div class="mb-4">
            <span class="h4 text-primary fw-bold">{{ formatPrice(product.price) }}</span>
          </div>

          <div class="mb-4">
            <h2 class="h6 text-muted mb-2">Description</h2>
            <p class="text-secondary">{{ product.description }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { products as productsApi } from "@/api/products.js";
import defaultProductImage from "@/assets/images/taiyaki-default-product.jpg";

const props = defineProps({
  product: {
    type: Object,
    required: true,
  },
});

const productImageUrl = computed(() => {
  if (props.product?.id) {
    return productsApi.getImageUrl(props.product.id);
  }
  return defaultProductImage;
});

// Format price
const formatPrice = (value) => {
  if (typeof value === 'number') {
    return `${value.toFixed(2)} €`;
  }
  return `${parseFloat(value).toFixed(2)} €`;
};

// Handle image error
const handleImageError = (event) => {
  event.target.src = defaultProductImage;
};
</script>

<style scoped>
.product-detail-image {
  width: 100%;
  height: 400px;
  object-fit: cover;
}
</style>
