<template>
  <RouterLink
    :to="productId ? `/products/${productId}` : '#'"
    class="text-decoration-none"
  >
    <div class="card product-card h-100 border-0 shadow-sm clickable-card">
      <!-- Image + rating -->
      <div class="product-image-wrapper position-relative">
        <img
          :src="image"
          :alt="title"
          class="product-image w-100"
        />
        <div class="card-body d-flex flex-column">
          <div class="d-flex justify-content-between align-items-baseline mb-2">
            <span class="fs-5 text-dark">{{ title }}</span>
            <span class="fw-semibold fs-5 text-dark">{{ price.toFixed(2) }} €</span>
          </div>
        </div>
      </div>
    </div>
  </RouterLink>
</template>

<script setup>
import { ref } from "vue";
import { RouterLink } from "vue-router";
import defaultProductImage from "@/assets/images/taiyaki-default-product.jpg";

const props = defineProps({
  productId: {
    type: String,
    required: false,
    default: null,
  },
  title: {
    type: String,
    required: true,
  },
  price: {
    type: Number,
    required: true,
  },
  rating: {
    type: Number,
    default: 4, // 0–5
  },
  sizes: {
    type: Array,
    default: () => ["3 pcs", "9 pcs", "24 pcs"],
  },
  // optional override, but defaults to the Taiyaki image
  image: {
    type: String,
    default: defaultProductImage,
  },
});

const emit = defineEmits(["add-to-cart"]);

const selectedSize = ref(props.sizes[0] ?? null);

const handleAddToCart = () => {
  emit("add-to-cart", {
    title: props.title,
    price: props.price,
    size: selectedSize.value,
  });
};
</script>

<style scoped>
.product-image-wrapper {
  background-color: #f3f3f3;
}

.product-image {
  height: 220px; /* adjust as you like */
  object-fit: cover;
  display: block;
}

.clickable-card {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.clickable-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 0.5rem 1.5rem rgba(0, 0, 0, 0.15) !important;
}

.size-pill {
  border-radius: 999px;
  background-color: #e5e5e5;
  border: none;
  padding-inline: 1.25rem;
}

/* Active size uses brand-ish highlight */
.size-pill-active {
  background-color: var(--taiyaki-primary);
  color: #fff;
}
</style>
