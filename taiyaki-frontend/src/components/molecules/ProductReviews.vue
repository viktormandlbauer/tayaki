<template>
  <div class="card border-0 shadow-sm">
    <div class="card-body">
      <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="h4 mb-0">Customer Reviews</h2>
        <button
          v-if="isAuthenticated"
          class="btn btn-sm btn-outline-primary"
          @click="showAddReviewForm = !showAddReviewForm"
        >
          <i class="bi bi-plus-circle me-2"></i>Write a Review
        </button>
      </div>

      <!-- Add Review Form -->
      <div v-if="showAddReviewForm && isAuthenticated" class="card bg-light mb-4">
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
</template>

<script setup>
import { ref, computed } from "vue";
import { reviews as reviewsApi } from "@/api/products.js";
import { useAuthStore } from "@/stores/auth.js";

const props = defineProps({
  productId: {
    type: [String, Number],
    required: true,
  },
  reviews: {
    type: Array,
    default: () => [],
  },
  loadingReviews: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(['review-submitted']);

const auth = useAuthStore();
const isAuthenticated = computed(() => auth.isAuthed);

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

// Submit review
const submitReview = async () => {
  try {
    submittingReview.value = true;
    reviewError.value = null;
    reviewSuccess.value = null;

    const createdReview = await reviewsApi.create(props.productId, {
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

    // Emit event to parent to reload reviews
    emit('review-submitted');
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
    /* eslint-disable-next-line no-undef */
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

// Get review image URL
const getReviewImageUrl = (reviewId) => {
  return reviewsApi.getImageUrl(reviewId);
};

// Handle review image error
const handleReviewImageError = (event) => {
  event.target.style.display = "none";
};
</script>

<style scoped>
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
