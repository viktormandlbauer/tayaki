<template>
  <div class="container mt-4 mb-5">
    <div class="card reviews-card">
      <div class="card-body">
        <h1 class="h4 mb-4">My Reviews</h1>

        <!-- Loading overlay -->
        <div v-if="loadingReviews" class="loading-overlay" aria-live="polite" aria-busy="true">
          <div class="text-center">
            <div class="spinner-border" role="status">
              <span class="visually-hidden">Loading...</span>
            </div>
            <div class="mt-2 small text-muted">Loading your reviews…</div>
          </div>
        </div>

        <!-- Content -->
        <div :class="{ 'content-disabled': loadingReviews }">
          <!-- Empty state -->
          <div v-if="!loadingReviews && userReviews.length === 0" class="text-center py-5">
            <i class="bi bi-chat-left-text text-muted" style="font-size: 4rem;"></i>
            <h2 class="h5 mt-3 text-muted">No reviews yet</h2>
            <p class="text-muted">You haven't written any reviews yet. Start by purchasing a product!</p>
            <RouterLink to="/" class="btn btn-primary mt-2">
              <i class="bi bi-shop me-2"></i>Browse Products
            </RouterLink>
          </div>

          <!-- Reviews list -->
          <div v-else class="reviews-list">
            <div
              v-for="review in userReviews"
              :key="review.id"
              class="review-item card mb-3"
            >
              <div class="card-body">
                <div class="d-flex justify-content-between align-items-start mb-3">
                  <div class="flex-grow-1">
                    <h3 class="h6 mb-1">{{ review.reviewTitle }}</h3>
                    <div class="d-flex align-items-center gap-2 mb-2">
                      <div class="rating">
                        <i
                          v-for="star in 5"
                          :key="star"
                          class="bi"
                          :class="star <= review.rating ? 'bi-star-fill text-warning' : 'bi-star text-muted'"
                        ></i>
                      </div>
                      <small class="text-muted">
                        {{ formatDate(review.createdDate) }}
                      </small>
                    </div>
                    <p class="mb-2 text-secondary">{{ review.reviewText }}</p>
                    <small class="text-muted">
                      <i class="bi bi-box-seam me-1"></i>Product: {{ review.productName || 'Unknown Product' }}
                    </small>
                  </div>

                  <!-- Review image if exists -->
                  <div v-if="review.imageId" class="ms-3">
                    <img
                      :src="getReviewImageUrl(review.id)"
                      :alt="review.reviewTitle"
                      class="review-image rounded"
                      style="width: 100px; height: 100px; object-fit: cover;"
                      @error="handleImageError"
                    />
                  </div>
                </div>

                <!-- Action buttons -->
                <div class="d-flex gap-2">
                  <button
                    type="button"
                    class="btn btn-sm btn-outline-primary"
                    @click="editReview(review)"
                  >
                    <i class="bi bi-pencil me-1"></i>Edit
                  </button>
                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger"
                    @click="deleteReview(review)"
                  >
                    <i class="bi bi-trash me-1"></i>Delete
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Edit Review Modal -->
    <div class="modal fade" ref="editModalEl" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Edit Review</h5>
            <button
              type="button"
              class="btn-close"
              @click="closeEditModal"
              aria-label="Close"
            ></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="saveReview">
              <div class="mb-3">
                <label for="editReviewTitle" class="form-label">Review Title</label>
                <input
                  id="editReviewTitle"
                  v-model="editFormData.reviewTitle"
                  type="text"
                  class="form-control"
                  required
                />
              </div>

              <div class="mb-3">
                <label for="editReviewText" class="form-label">Your Review</label>
                <textarea
                  id="editReviewText"
                  v-model="editFormData.reviewText"
                  class="form-control"
                  rows="4"
                  required
                ></textarea>
              </div>

              <div class="mb-3">
                <label for="editRating" class="form-label">Rating</label>
                <div class="rating-input">
                  <button
                    v-for="star in 5"
                    :key="star"
                    type="button"
                    class="btn btn-link p-0 me-1"
                    @click="editFormData.rating = star"
                  >
                    <i
                      class="bi fs-4"
                      :class="star <= editFormData.rating ? 'bi-star-fill text-warning' : 'bi-star text-muted'"
                    ></i>
                  </button>
                </div>
              </div>

              <div v-if="errorMessage" class="alert alert-danger">{{ errorMessage }}</div>

              <div class="d-flex justify-content-end gap-2">
                <button type="button" class="btn btn-secondary" @click="closeEditModal">
                  Cancel
                </button>
                <button type="submit" class="btn btn-primary" :disabled="saving">
                  <span v-if="saving" class="spinner-border spinner-border-sm me-2"></span>
                  Save Changes
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>

    <!-- Error/Success Toast -->
    <div class="modal fade" ref="messageModalEl" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">{{ messageTitle }}</h5>
            <button
              type="button"
              class="btn-close"
              @click="hideMessageModal"
              aria-label="Close"
            ></button>
          </div>
          <div class="modal-body">
            {{ messageText }}
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-outline-primary" @click="hideMessageModal">
              OK
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from "vue";
import { reviews as reviewsApi } from "@/api/products.js";
import { products as productsApi } from "@/api/products.js";
import { Modal } from "bootstrap";

const loadingReviews = ref(false);
const saving = ref(false);
const userReviews = ref([]);
const errorMessage = ref("");
const messageTitle = ref("");
const messageText = ref("");

const editModalEl = ref(null);
const messageModalEl = ref(null);
let editModalInstance = null;
let messageModalInstance = null;
let messageModalTimer = null;
const AUTO_HIDE_MS = 4000;

const editFormData = ref({
  id: null,
  reviewTitle: "",
  reviewText: "",
  rating: 5,
  productId: null,
  productName: "",
});

/** ===== Load all products and their reviews to find user's reviews ===== */
async function loadUserReviews() {
  loadingReviews.value = true;
  errorMessage.value = "";

  try {
    // Get all products
    const allProducts = await productsApi.getAll();
    const allReviews = [];

    // For each product, get its reviews
    for (const product of allProducts) {
      try {
        const productReviews = await reviewsApi.getByProduct(product.id);
        // Add product name to each review for display
        productReviews.forEach(review => {
          review.productId = product.id;
          review.productName = product.name;
        });
        allReviews.push(...productReviews);
      } catch (err) {
        console.warn(`Failed to load reviews for product ${product.id}:`, err);
      }
    }

    // Note: Since there's no user ID in the review DTO, we're showing all reviews
    // In a real implementation, the backend should filter by current user
    userReviews.value = allReviews;
  } catch (err) {
    console.error("Failed to load reviews:", err);
    showMessage("Error", err.response?.data?.message || "Failed to load reviews");
  } finally {
    loadingReviews.value = false;
  }
}

/** ===== Format date ===== */
function formatDate(dateString) {
  if (!dateString) return "Unknown date";
  const date = new Date(dateString);
  return date.toLocaleDateString("en-US", {
    year: "numeric",
    month: "long",
    day: "numeric",
  });
}

/** ===== Get review image URL ===== */
function getReviewImageUrl(reviewId) {
  return reviewsApi.getImageUrl(reviewId);
}

/** ===== Handle image error ===== */
function handleImageError(event) {
  event.target.style.display = "none";
}

/** ===== Edit review ===== */
function editReview(review) {
  editFormData.value = {
    id: review.id,
    reviewTitle: review.reviewTitle,
    reviewText: review.reviewText,
    rating: review.rating,
    productId: review.productId,
    productName: review.productName,
  };
  errorMessage.value = "";
  ensureEditModal();
  editModalInstance?.show();
}

/** ===== Save review ===== */
async function saveReview() {
  errorMessage.value = "";
  saving.value = true;

  try {
    await reviewsApi.update(editFormData.value.id, {
      reviewTitle: editFormData.value.reviewTitle,
      reviewText: editFormData.value.reviewText,
      rating: editFormData.value.rating,
    });

    await loadUserReviews();
    closeEditModal();
    showMessage("Success", "Review updated successfully!");
  } catch (err) {
    console.error("Failed to update review:", err);
    errorMessage.value = err.response?.data?.message || "Failed to update review";
  } finally {
    saving.value = false;
  }
}

/** ===== Delete review ===== */
async function deleteReview(review) {
  /* eslint-disable-next-line no-undef */
  if (!confirm(`Are you sure you want to delete your review "${review.reviewTitle}"?`)) {
    return;
  }

  try {
    await reviewsApi.delete(review.id);
    await loadUserReviews();
    showMessage("Success", "Review deleted successfully!");
  } catch (err) {
    console.error("Failed to delete review:", err);
    showMessage("Error", err.response?.data?.message || "Failed to delete review");
  }
}

/** ===== Modal management ===== */
function ensureEditModal() {
  if (!editModalInstance && editModalEl.value) {
    editModalInstance = new Modal(editModalEl.value, {
      backdrop: true,
      keyboard: true,
      focus: true,
    });
  }
}

function closeEditModal() {
  editModalInstance?.hide();
  errorMessage.value = "";
}

function ensureMessageModal() {
  if (!messageModalInstance && messageModalEl.value) {
    messageModalInstance = new Modal(messageModalEl.value, {
      backdrop: true,
      keyboard: true,
      focus: true,
    });
  }
}

function showMessage(title, text) {
  messageTitle.value = title;
  messageText.value = text;
  ensureMessageModal();
  messageModalInstance?.show();

  clearTimeout(messageModalTimer);
  messageModalTimer = setTimeout(() => {
    hideMessageModal();
  }, AUTO_HIDE_MS);
}

function hideMessageModal() {
  messageModalInstance?.hide();
  clearTimeout(messageModalTimer);
  messageModalTimer = null;
}

onMounted(() => {
  loadUserReviews();
});

onBeforeUnmount(() => {
  editModalInstance?.dispose?.();
  editModalInstance = null;
  messageModalInstance?.dispose?.();
  messageModalInstance = null;
  clearTimeout(messageModalTimer);
  messageModalTimer = null;
});
</script>

<style scoped>
.reviews-card {
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 1rem;
  box-shadow: 0 0.75rem 2rem rgba(0, 0, 0, 0.25);
}

/* Make overlay position relative to card body */
.reviews-card .card-body {
  position: relative;
}

/* Loading overlay */
.loading-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(2px);
  border-radius: 1rem;
  z-index: 10;
}

/* Disable interaction + dim content while loading */
.content-disabled {
  pointer-events: none;
  opacity: 0.6;
}

/* Review item card */
.review-item {
  background-color: #fff;
  border: 1px solid rgba(0, 0, 0, 0.1);
  transition: box-shadow 0.2s ease;
}

.review-item:hover {
  box-shadow: 0 0.25rem 0.75rem rgba(0, 0, 0, 0.1);
}

/* Rating stars */
.rating {
  display: inline-flex;
  gap: 0.125rem;
}

.rating-input {
  display: flex;
  gap: 0.25rem;
}

.rating-input .btn-link {
  text-decoration: none;
}

.rating-input .btn-link:hover {
  transform: scale(1.1);
}

/* Review image */
.review-image {
  border: 2px solid #f0f0f0;
}
</style>
