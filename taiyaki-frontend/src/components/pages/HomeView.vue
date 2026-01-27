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
      <SearchBar v-model="searchQuery"/>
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
          v-for="product in filteredProducts"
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
      <div v-if="!loading && !error && filteredProducts.length === 0" class="row justify-content-center mt-5">
        <div class="col-md-8 col-lg-6">
          <div class="text-center p-5 rounded-3 bg-light bg-opacity-75 border border-light-subtle shadow-sm">
            <div class="display-1 mb-3">🐟❓</div>
            <h3 class="h4 mb-3">No flavors found</h3>
            <p class="mb-0">
              We couldn't find any Taiyaki matching your search.<br>
              Try searching for "Bean", "Custard" or check back later!
            </p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from "vue";
import { products as productsApi } from "@/api/products.js";
import ProductCard from "@/components/molecules/ProductCard.vue";
import SearchBar from '@/components/molecules/SearchBar.vue';

// State
const allProducts = ref([]);
const filteredProducts = ref([]);
const searchQuery = ref('');
const loading = ref(false);
const error = ref(null);
let debounceTimeout = null;

// Fetch products from the backend
const loadProducts = async () => {
  try {
    loading.value = true;
    error.value = null;
    allProducts.value = await productsApi.getAll();
    filteredProducts.value = allProducts.value; // Initial view
  } catch (err) {
    error.value = "Failed to load products: " + (err.response?.data?.message || err.message);
    console.error("Error loading products:", err);
  } finally {
    loading.value = false;
  }
};

// Search
const performSearch = (query) => {
  if (!query) {
    filteredProducts.value = allProducts.value;
    return;
  }

  const lowerQuery = query.toLowerCase();
  filteredProducts.value = allProducts.value.filter(product =>
      product.name.toLowerCase().includes(lowerQuery)
  );
};

// Watcher with Debounce
watch(searchQuery, (newQuery) => {
  if (debounceTimeout) clearTimeout(debounceTimeout);

  debounceTimeout = setTimeout(() => {
    performSearch(newQuery);
  }, 300);
});

// Get product image URL
const getProductImageUrl = (productId) => {
  return productsApi.getImageUrl(productId);
};

// Load products when component mounts
onMounted(() => {
  loadProducts();
});
</script>
