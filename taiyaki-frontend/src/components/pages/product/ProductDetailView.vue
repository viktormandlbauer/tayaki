<template>
  <div class="container mt-4 mb-5">
    <!-- Loading state -->
    <div v-if="loading" class="text-center py-5">
      <div class="spinner-border text-primary" role="status">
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
        <RouterLink to="/" class="btn btn-sm btn-outline-secondary">
          <i class="bi bi-arrow-left me-2"></i>Back to Products
        </RouterLink>
      </div>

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

      <!-- Reviews Section -->
      <div class="card border-0 shadow-sm mt-4">
        <div class="card-body">
          <div class="d-flex justify-content-between align-items-center mb-4">
            <h2 class="h4 mb-0">Customer Reviews</h2>
            <button
              class="btn btn-sm btn-outline-primary"
              @click="showAddReviewForm = !showAddReviewForm"
            >
              <i class="bi bi-plus-circle me-2"></i>Write a Review
            </button>
          </div>

          <!-- Add Review Form -->
          <div v-if="showAddReviewForm" class="card bg-light mb-4">
            <div class="card-body">
              <h3 class="h6 mb-3">Write Your Review</h3>
              <form @submit.prevent="submitReview">
                <div class="mb-3">
                  <label for="reviewTitle" class="form-label">Review Title</label>
                  <input
                    id="reviewTitle"
                    v-model="newReview.reviewTitle"
                    type="text"
                    class="form-control"
                    placeholder="Great taiyaki!"
                    required
                  />
                </div>
                <div class="mb-3">
                  <label for="reviewText" class="form-label">Your Review</label>
                  <textarea
                    id="reviewText"
                    v-model="newReview.reviewText"
                    class="form-control"
                    rows="4"
                    placeholder="Share your experience..."
                    required
                  ></textarea>
                </div>
                <div class="mb-3">
                  <label for="reviewImage" class="form-label">Add Photo (Optional)</label>
                  <input
                    id="reviewImage"
                    ref="reviewImageInput"
                    type="file"
                    class="form-control"
                    accept="image/*"
                    @change="handleReviewImageSelect"
                  />
                  <small class="text-muted">Upload a photo to share with your review</small>
                  <!-- Image preview -->
                  <div v-if="reviewImagePreview" class="mt-2">
                    <img
                      :src="reviewImagePreview"
                      alt="Review image preview"
                      class="img-thumbnail"
                      style="max-width: 200px; max-height: 200px; object-fit: cover;"
                    />
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-danger ms-2"
                      @click="removeReviewImage"
                    >
                      Remove
                    </button>
                  </div>
                </div>
                <div class="d-flex gap-2">
                  <button type="submit" class="btn btn-primary" :disabled="submittingReview">
                    <span v-if="submittingReview" class="spinner-border spinner-border-sm me-2"></span>
                    {{ submittingReview ? 'Submitting...' : 'Submit Review' }}
                  </button>
                  <button
                    type="button"
                    class="btn btn-secondary"
                    @click="cancelReview"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          </div>

          <!-- Success message -->
          <div v-if="reviewSuccess" class="alert alert-success alert-dismissible fade show" role="alert">
            {{ reviewSuccess }}
            <button type="button" class="btn-close" @click="reviewSuccess = null"></button>
          </div>

          <!-- Error message -->
          <div v-if="reviewError" class="alert alert-danger alert-dismissible fade show" role="alert">
            {{ reviewError }}
            <button type="button" class="btn-close" @click="reviewError = null"></button>
          </div>

          <!-- Loading reviews -->
          <div v-if="loadingReviews" class="text-center py-4">
            <div class="spinner-border spinner-border-sm text-primary" role="status">
              <span class="visually-hidden">Loading reviews...</span>
            </div>
          </div>

          <!-- Reviews list -->
          <div v-else-if="reviews.length > 0" class="reviews-list">
            <div
              v-for="review in reviews"
              :key="review.id"
              class="review-item border-bottom pb-3 mb-3"
            >
              <div class="d-flex justify-content-between align-items-start mb-2">
                <div>
                  <h4 class="h6 mb-1">{{ review.reviewTitle }}</h4>
                  <small class="text-muted">
                    {{ formatDate(review.createdDate) }}
                  </small>
                </div>
              </div>
              <p class="mb-2 text-secondary">{{ review.reviewText }}</p>
              <!-- Review image -->
              <div v-if="review.imageId" class="mt-2">
                <img
                  :src="getReviewImageUrl(review.id)"
                  alt="Review image"
                  class="img-thumbnail review-image"
                  @error="handleReviewImageError"
                />
              </div>
            </div>
          </div>

          <!-- No reviews -->
          <div v-else class="text-center py-4 text-muted">
            <i class="bi bi-chat-left-text fs-1 mb-3 d-block"></i>
            <p>No reviews yet. Be the first to review this product!</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { useRoute, RouterLink } from "vue-router";
import { products as productsApi, reviews as reviewsApi } from "@/api/products.js";
import defaultProductImage from "@/assets/images/taiyaki-default-product.jpg";

const route = useRoute();
const productId = route.params.id;

const product = ref(null);
const reviews = ref([]);
const loading = ref(false);
const loadingReviews = ref(false);
const error = ref(null);
const reviewError = ref(null);
const reviewSuccess = ref(null);
const showAddReviewForm = ref(false);
const submittingReview = ref(false);
const selectedReviewImage = ref(null);
const reviewImagePreview = ref(null);
const reviewImageInput = ref(null);

const newReview = ref({
  reviewTitle: "",
  reviewText: "",
  rating: 5,
});

const productImageUrl = computed(() => {
  if (product.value?.id) {
    return productsApi.getImageUrl(product.value.id);
  }
  return defaultProductImage;
});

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

// Submit review
const submitReview = async () => {
  try {
    submittingReview.value = true;
    reviewError.value = null;
    reviewSuccess.value = null;

    const createdReview = await reviewsApi.create(productId, {
      reviewTitle: newReview.value.reviewTitle,
      reviewText: newReview.value.reviewText,
      rating: newReview.value.rating,
    });

    // Upload image if selected
    if (selectedReviewImage.value && createdReview.id) {
      try {
        await reviewsApi.uploadImage(createdReview.id, selectedReviewImage.value);
        reviewSuccess.value = "Review submitted successfully with image!";
      } catch (imgErr) {
        console.error("Error uploading review image:", imgErr);
        reviewSuccess.value = "Review submitted, but image upload failed.";
      }
    } else {
      reviewSuccess.value = "Review submitted successfully!";
    }

    // Reset form
    newReview.value = { reviewTitle: "", reviewText: "", rating: 5 };
    selectedReviewImage.value = null;
    reviewImagePreview.value = null;
    if (reviewImageInput.value) {
      reviewImageInput.value.value = "";
    }
    showAddReviewForm.value = false;

    // Reload reviews
    await loadReviews();
  } catch (err) {
    reviewError.value = "Failed to submit review: " + (err.response?.data?.message || err.message);
    console.error("Error submitting review:", err);
  } finally {
    submittingReview.value = false;
  }
};

// Handle review image selection
const handleReviewImageSelect = (event) => {
  const file = event.target.files[0];
  if (file) {
    if (!file.type.startsWith("image/")) {
      reviewError.value = "Please select a valid image file.";
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      reviewError.value = "Image size must be less than 5MB.";
      return;
    }
    selectedReviewImage.value = file;
    // Create preview
    const reader = new FileReader();
    reader.onload = (e) => {
      reviewImagePreview.value = e.target.result;
    };
    reader.readAsDataURL(file);
  }
};

// Remove review image
const removeReviewImage = () => {
  selectedReviewImage.value = null;
  reviewImagePreview.value = null;
  if (reviewImageInput.value) {
    reviewImageInput.value.value = "";
  }
};

// Cancel review
const cancelReview = () => {
  showAddReviewForm.value = false;
  newReview.value = { reviewTitle: "", reviewText: "", rating: 5 };
  selectedReviewImage.value = null;
  reviewImagePreview.value = null;
  if (reviewImageInput.value) {
    reviewImageInput.value.value = "";
  }
  reviewError.value = null;
};

// Add to cart (placeholder)
const addToCart = () => {
  alert(`Added "${product.value.name}" to cart!`);
};

// Format price
const formatPrice = (value) => {
  if (typeof value === 'number') {
    return `${value.toFixed(2)} €`;
  }
  return `${parseFloat(value).toFixed(2)} €`;
};

// Format date
const formatDate = (dateString) => {
  if (!dateString) return "";
  const date = new Date(dateString);
  return date.toLocaleDateString("en-US", {
    year: "numeric",
    month: "long",
    day: "numeric",
  });
};

// Handle image error
const handleImageError = (event) => {
  event.target.src = defaultProductImage;
};

// Get review image URL
const getReviewImageUrl = (reviewId) => {
  return reviewsApi.getImageUrl(reviewId);
};

// Handle review image error
const handleReviewImageError = (event) => {
  event.target.style.display = "none";
};

// Load data on mount
onMounted(async () => {
  await loadProduct();
  await loadReviews();
});
</script>

<style scoped>
.product-detail-image {
  width: 100%;
  height: 400px;
  object-fit: cover;
}

.review-image {
  max-width: 300px;
  max-height: 300px;
  object-fit: cover;
  cursor: pointer;
}

.review-item:last-child {
  border-bottom: none !important;
  margin-bottom: 0 !important;
  padding-bottom: 0 !important;
}
</style>
