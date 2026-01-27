<template>
  <div class="container mt-4 mb-5">
    <div class="card admin-card">
      <div class="card-body">
        <div class="d-flex flex-wrap justify-content-between align-items-center mb-3">
          <h1 class="h4 mb-2">Product Management</h1>

          <input
            v-model="search"
            type="text"
            class="form-control form-control-sm"
            placeholder="Search products..."
            style="max-width: 300px"
          />
        </div>

        <!-- Add / edit product form -->
        <section class="mb-4">
          <h2 class="h6 mb-3">{{ editMode ? 'Edit Product' : 'Add New Product' }}</h2>
          <form @submit.prevent="saveProduct">
            <div class="row g-2 mb-2">
              <div class="col-md-6">
                <input
                  v-model="newProduct.name"
                  type="text"
                  class="form-control form-control-sm"
                  placeholder="Product name"
                  required
                />
              </div>
              <div class="col-md-6">
                <textarea
                  v-model="newProduct.description"
                  class="form-control form-control-sm"
                  placeholder="Description"
                  rows="1"
                  required
                ></textarea>
              </div>
            </div>
            <div class="row g-2">
              <div class="col-md-3">
                <input
                  v-model.number="newProduct.price"
                  type="number"
                  step="0.01"
                  min="0"
                  class="form-control form-control-sm"
                  placeholder="Price (€)"
                  required
                />
              </div>
              <div class="col-md-3">
                <select
                  v-model="newProduct.flavour"
                  class="form-select form-select-sm"
                  required
                >
                  <option value="" disabled>Select flavour</option>
                  <option v-for="flavour in flavours" :key="flavour.id" :value="flavour.name">
                    {{ flavour.name }}
                  </option>
                </select>
              </div>
              <div class="col-md-4">
                <input
                  type="file"
                  ref="imageInput"
                  class="form-control form-control-sm"
                  accept="image/*"
                  @change="handleImageSelect"
                />
              </div>
              <div class="col-md-2 d-grid">
                <button type="submit" class="btn btn-sm btn-primary" :disabled="loading">
                  {{ loading ? 'Saving...' : (editMode ? 'Update' : 'Add') }}
                </button>
              </div>
            </div>
            <div v-if="editMode" class="mt-2">
              <button type="button" class="btn btn-sm btn-secondary" @click="cancelEdit">
                Cancel Edit
              </button>
            </div>
          </form>
        </section>

        <!-- Loading state -->
        <div v-if="loading && !products.length" class="text-center py-4">
          <div class="spinner-border text-primary" role="status">
            <span class="visually-hidden">Loading...</span>
          </div>
        </div>

        <!-- Error message -->
        <div v-if="error" class="alert alert-danger alert-dismissible fade show" role="alert">
          {{ error }}
          <button type="button" class="btn-close" @click="error = null"></button>
        </div>

        <!-- Success message -->
        <div v-if="successMessage" class="alert alert-success alert-dismissible fade show" role="alert">
          {{ successMessage }}
          <button type="button" class="btn-close" @click="successMessage = null"></button>
        </div>

        <!-- Product list -->
        <div class="table-responsive">
          <table class="table align-middle mb-0">
            <thead>
            <tr>
              <th scope="col">Image</th>
              <th scope="col">Product</th>
              <th scope="col">Flavour</th>
              <th scope="col" class="text-center">Price</th>
              <th scope="col" class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="product in filteredProducts" :key="product.id">
              <td>
                <img
                  v-if="product.id"
                  :src="getProductImageUrl(product.id)"
                  alt="Product image"
                  class="img-thumbnail"
                  style="width: 60px; height: 60px; object-fit: cover"
                  @error="handleImageError"
                />
                <div v-else class="bg-secondary" style="width: 60px; height: 60px"></div>
              </td>
              <td>
                <div class="fw-semibold">{{ product.name }}</div>
                <small class="text-muted">{{ product.description }}</small>
              </td>
              <td>
                <span class="badge bg-info-subtle text-info">{{ product.flavour }}</span>
              </td>
              <td class="text-center">
                {{ formatPrice(product.price) }}
              </td>
              <td class="text-end">
                <button
                  type="button"
                  class="btn btn-sm btn-outline-primary me-1"
                  @click="editProduct(product)"
                  :disabled="loading"
                >
                  Edit
                </button>
                <button
                  type="button"
                  class="btn btn-sm btn-outline-danger"
                  @click="deleteProduct(product)"
                  :disabled="loading"
                >
                  Delete
                </button>
              </td>
            </tr>
            <tr v-if="filteredProducts.length === 0 && !loading">
              <td colspan="5" class="text-center text-muted py-4">
                No products found.
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/* eslint-disable no-undef */
import { computed, onMounted, ref, onBeforeUnmount } from "vue"
import { products as productsApi, flavours as flavoursApi } from "@/api/products.js"
import { http } from "@/api/http.js"

const search = ref("")
const products = ref([])
const flavours = ref([])
const loading = ref(false)
const error = ref(null)
const successMessage = ref(null)
const editMode = ref(false)
const selectedImage = ref(null)
const imageInput = ref(null)
const productImageBlobUrls = ref({})

const newProduct = ref({
  name: "",
  description: "",
  price: null,
  flavour: "",
})

// Load products and flavours on mount
onMounted(async () => {
  await loadProducts()
  await loadFlavours()
})

/** ===== Fetch product image with authentication ===== */
async function fetchProductImage(productId) {
  if (!productId) return null

  try {
    const response = await http.get(`/api/products/${encodeURIComponent(productId)}/image`, {
      responseType: 'blob'
    })

    const blob = new Blob([response.data], { type: response.headers['content-type'] || 'image/jpeg' })
    return URL.createObjectURL(blob)
  } catch (err) {
    console.warn(`Failed to load image for product ${productId}:`, err)
    return null
  }
}

/** ===== Load all product images ===== */
async function loadProductImages() {
  // Clear old blob URLs
  Object.values(productImageBlobUrls.value).forEach(url => URL.revokeObjectURL(url))
  productImageBlobUrls.value = {}

  // Fetch images for all products
  for (const product of products.value) {
    if (product.id) {
      const blobUrl = await fetchProductImage(product.id)
      if (blobUrl) {
        productImageBlobUrls.value[product.id] = blobUrl
      }
    }
  }
}

const loadProducts = async () => {
  try {
    loading.value = true
    error.value = null
    products.value = await productsApi.getAll()
    // Load images with authentication after products are loaded
    await loadProductImages()
  } catch (err) {
    error.value = "Failed to load products: " + (err.response?.data?.message || err.message)
    console.error("Error loading products:", err)
  } finally {
    loading.value = false
  }
}

const loadFlavours = async () => {
  try {
    flavours.value = await flavoursApi.getAll()
  } catch (err) {
    console.error("Error loading flavours:", err)
  }
}

const filteredProducts = computed(() => {
  if (!search.value) return products.value

  const searchLower = search.value.toLowerCase()
  return products.value.filter((p) =>
    p.name.toLowerCase().includes(searchLower) ||
    p.description.toLowerCase().includes(searchLower) ||
    p.flavour.toLowerCase().includes(searchLower)
  )
})

const formatPrice = (value) => {
  if (typeof value === 'number') {
    return `${value.toFixed(2)} €`
  }
  return `${parseFloat(value).toFixed(2)} €`
}

const handleImageSelect = (event) => {
  const file = event.target.files[0]
  if (file) {
    selectedImage.value = file
  }
}

const saveProduct = async () => {
  try {
    loading.value = true
    error.value = null
    successMessage.value = null

    let savedProduct

    if (editMode.value) {
      // Update existing product
      savedProduct = await productsApi.update(newProduct.value.id, {
        name: newProduct.value.name,
        description: newProduct.value.description,
        price: newProduct.value.price,
        flavour: newProduct.value.flavour,
      })
      successMessage.value = "Product updated successfully!"
    } else {
      // Create new product
      savedProduct = await productsApi.create({
        name: newProduct.value.name,
        description: newProduct.value.description,
        price: newProduct.value.price,
        flavour: newProduct.value.flavour,
      })
      successMessage.value = "Product created successfully!"
    }

    // Upload image if selected
    if (selectedImage.value && savedProduct.id) {
      try {
        await productsApi.uploadImage(savedProduct.id, selectedImage.value)
        successMessage.value += " Image uploaded successfully!"
      } catch (imgErr) {
        console.error("Error uploading image:", imgErr)
        error.value = "Product saved but image upload failed: " + (imgErr.response?.data?.message || imgErr.message)
      }
    }

    // Reload products and reset form
    await loadProducts()
    resetForm()
  } catch (err) {
    error.value = "Failed to save product: " + (err.response?.data?.message || err.message)
    console.error("Error saving product:", err)
  } finally {
    loading.value = false
  }
}

const editProduct = (product) => {
  editMode.value = true
  newProduct.value = {
    id: product.id,
    name: product.name,
    description: product.description,
    price: product.price,
    flavour: product.flavour,
  }
  selectedImage.value = null
  if (imageInput.value) {
    imageInput.value.value = ""
  }
  window.scrollTo({ top: 0, behavior: "smooth" })
}

const cancelEdit = () => {
  resetForm()
}

const deleteProduct = async (product) => {
  if (!confirm(`Delete product "${product.name}"?`)) return

  try {
    loading.value = true
    error.value = null
    successMessage.value = null

    await productsApi.delete(product.id)
    successMessage.value = "Product deleted successfully!"
    await loadProducts()
  } catch (err) {
    error.value = "Failed to delete product: " + (err.response?.data?.message || err.message)
    console.error("Error deleting product:", err)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  editMode.value = false
  newProduct.value = {
    name: "",
    description: "",
    price: null,
    flavour: "",
  }
  selectedImage.value = null
  if (imageInput.value) {
    imageInput.value.value = ""
  }
}

const getProductImageUrl = (productId) => {
  if (productImageBlobUrls.value[productId]) {
    return productImageBlobUrls.value[productId]
  }
  return null
}

const handleImageError = (event) => {
  // Set a placeholder or hide the image on error
  event.target.style.display = "none"
}

onBeforeUnmount(() => {
  // Clean up all blob URLs to prevent memory leaks
  Object.values(productImageBlobUrls.value).forEach(url => URL.revokeObjectURL(url))
  productImageBlobUrls.value = {}
})
</script>

<style scoped>
</style>
