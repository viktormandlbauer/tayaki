<template>
  <div class="container mt-4 mb-5">
    <!-- Loading state -->
    <div v-if="loading" class="text-center py-5">
      <div class="spinner-border text-primary " role="status">
        <span class="visually-hidden">Loading...</span>
      </div>
      <p class="mt-3 text-muted">Loading product details...</p>
    </div>

    <!-- Error state -->
    <div v-else-if="error" class="alert alert-danger" role="alert">
      {{ error }}
      <div class="mt-3">
        <RouterLink to="/" class="btn btn-outline-primary">
          Back to Home
        </RouterLink>
      </div>
    </div>

    <!-- Product details -->
    <div v-else-if="product">
      <!-- Back button -->
      <div class="mb-3">
        <RouterLink to="/" class="btn btn-sm btn-outline-secondary bg-white">
          <i class="bi bi-arrow-left me-2"></i>Back to Products
        </RouterLink>
      </div>

      <!-- Product Details Component -->
      <ProductDetails :product="product" />

      <!-- Reviews Section Component -->
      <div class="mt-4">
        <ProductReviews
          :product-id="productId"
          :reviews="reviews"
          :loading-reviews="loadingReviews"
          @review-submitted="loadReviews"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute, RouterLink } from "vue-router";
import { products as productsApi, reviews as reviewsApi } from "@/api/products.js";
import ProductDetails from "@/components/molecules/ProductDetails.vue";
import ProductReviews from "@/components/molecules/ProductReviews.vue";

const route = useRoute();
const productId = route.params.id;

const product = ref(null);
const reviews = ref([]);
const loading = ref(false);
const loadingReviews = ref(false);
const error = ref(null);

// Load product details
const loadProduct = async () => {
  try {
    loading.value = true;
    error.value = null;
    product.value = await productsApi.getById(productId);
  } catch (err) {
    error.value = "Failed to load product: " + (err.response?.data?.message || err.message);
    console.error("Error loading product:", err);
  } finally {
    loading.value = false;
  }
};

// Load reviews
const loadReviews = async () => {
  try {
    loadingReviews.value = true;
    reviews.value = await reviewsApi.getByProduct(productId);
  } catch (err) {
    console.error("Error loading reviews:", err);
    // Don't show error for reviews, just log it
  } finally {
    loadingReviews.value = false;
  }
};

// Load data on mount
onMounted(async () => {
  await loadProduct();
  await loadReviews();
});
</script>

<style scoped>
/* Styles are now in the molecule components */
</style>
