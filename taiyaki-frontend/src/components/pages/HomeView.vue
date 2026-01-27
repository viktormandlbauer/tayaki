<template>
  <div class="container mt-4 mb-5">
    <!-- Hero / Jumbotron -->
    <section
      class="p-5 mb-4 rounded-3 text-center text-white"
      style="background-color: var(--taiyaki-primary);"
    >
      <h1 class="display-5 fw-bold mb-3">
        Welcome to Taiyaki!
      </h1>
      <div class="container py-5">
        <p class="fs-5 mb-4 mx-auto" style="max-width: 800px;">
          Discover the delightful world of Taiyaki, Japan’s beloved
          fish-shaped cake filled with sweet and savory flavors.
          Each of our Taiyaki is freshly baked with care, combining
          traditional recipes with creative twists. Whether you crave
          classic red bean, creamy custard, or something new and
          surprising, there’s a flavor waiting just for you.
        </p>
        <p class="fs-5 mb-0 mx-auto" style="max-width: 800px;">
          Treat yourself to a warm bite of happiness today!
          Your Taiyaki adventure starts below.
        </p>
      </div>
    </section>

    <!-- Products below hero (page becomes scrollable) -->
    <section class="mb-5">
      <!-- Loading state -->
      <div v-if="loading" class="text-center py-5">
        <div class="spinner-border text-primary" role="status">
          <span class="visually-hidden">Loading...</span>
        </div>
        <p class="mt-3 text-muted">Loading delicious taiyaki...</p>
      </div>

      <!-- Error state -->
      <div v-else-if="error" class="alert alert-danger" role="alert">
        {{ error }}
      </div>

      <!-- Products grid -->
      <div v-else class="row g-4">
        <div
          v-for="product in products"
          :key="product.id"
          class="col-12 col-sm-6 col-lg-4"
        >
          <ProductCard
            :product-id="product.id"
            :title="product.name"
            :price="parseFloat(product.price)"
            :rating="4"
            :image="getProductImageUrl(product.id)"
          />
        </div>
      </div>

      <!-- Empty state -->
      <div v-if="!loading && !error && products.length === 0" class="text-center py-5">
        <p class="text-muted">No products available at the moment.</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import ProductCard from "@/components/molecules/ProductCard.vue";
import { products as productsApi } from "@/api/products.js";

const products = ref([]);
const loading = ref(false);
const error = ref(null);

// Fetch products from the backend
const loadProducts = async () => {
  try {
    loading.value = true;
    error.value = null;
    products.value = await productsApi.getAll();
  } catch (err) {
    error.value = "Failed to load products: " + (err.response?.data?.message || err.message);
    console.error("Error loading products:", err);
  } finally {
    loading.value = false;
  }
};

// Get product image URL
const getProductImageUrl = (productId) => {
  return productsApi.getImageUrl(productId);
};

// Load products when component mounts
onMounted(() => {
  loadProducts();
});
</script>
