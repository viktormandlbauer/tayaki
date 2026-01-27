<template>
  <div class="container mt-4 mb-5">
    <div class="card admin-card">
      <div class="card-body">
        <div class="d-flex flex-wrap justify-content-between align-items-center mb-3">
          <h1 class="h4 mb-2">Flavour Management</h1>

          <input
            v-model="search"
            type="text"
            class="form-control form-control-sm"
            placeholder="Search flavours..."
            style="max-width: 300px"
          />
        </div>

        <!-- Add / edit flavour form -->
        <section class="mb-4">
          <h2 class="h6 mb-3">{{ editMode ? 'Edit Flavour' : 'Add New Flavour' }}</h2>
          <form @submit.prevent="saveFlavour">
            <div class="row g-2">
              <div class="col-md-10">
                <input
                  v-model="newFlavour.name"
                  type="text"
                  class="form-control form-control-sm"
                  placeholder="Flavour name"
                  required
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
        <div v-if="loading && !flavours.length" class="text-center py-4">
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

        <!-- Flavour list -->
        <div class="table-responsive">
          <table class="table align-middle mb-0">
            <thead>
            <tr>
              <th scope="col">Flavour Name</th>
              <th scope="col" class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="flavour in filteredFlavours" :key="flavour.id">
              <td>
                <span class="badge bg-info-subtle text-info fs-6">{{ flavour.name }}</span>
              </td>
              <td class="text-end">
                <button
                  type="button"
                  class="btn btn-sm btn-outline-primary me-1"
                  @click="editFlavour(flavour)"
                  :disabled="loading"
                >
                  Edit
                </button>
                <button
                  type="button"
                  class="btn btn-sm btn-outline-danger"
                  @click="deleteFlavour(flavour)"
                  :disabled="loading"
                >
                  Delete
                </button>
              </td>
            </tr>
            <tr v-if="filteredFlavours.length === 0 && !loading">
              <td colspan="2" class="text-center text-muted py-4">
                No flavours found.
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
import { computed, onMounted, ref } from "vue"
import { flavours as flavoursApi } from "@/api/products.js"

const search = ref("")
const flavours = ref([])
const loading = ref(false)
const error = ref(null)
const successMessage = ref(null)
const editMode = ref(false)

const newFlavour = ref({
  name: "",
})

// Load flavours on mount
onMounted(async () => {
  await loadFlavours()
})

const loadFlavours = async () => {
  try {
    loading.value = true
    error.value = null
    flavours.value = await flavoursApi.getAll()
  } catch (err) {
    error.value = "Failed to load flavours: " + (err.response?.data?.message || err.message)
    console.error("Error loading flavours:", err)
  } finally {
    loading.value = false
  }
}

const filteredFlavours = computed(() => {
  if (!search.value) return flavours.value

  const searchLower = search.value.toLowerCase()
  return flavours.value.filter((f) =>
    f.name.toLowerCase().includes(searchLower)
  )
})

const saveFlavour = async () => {
  try {
    loading.value = true
    error.value = null
    successMessage.value = null

    if (editMode.value) {
      // Update existing flavour
      await flavoursApi.update(newFlavour.value.id, {
        name: newFlavour.value.name,
      })
      successMessage.value = "Flavour updated successfully!"
    } else {
      // Create new flavour
      await flavoursApi.create({
        name: newFlavour.value.name,
      })
      successMessage.value = "Flavour created successfully!"
    }

    // Reload flavours and reset form
    await loadFlavours()
    resetForm()
  } catch (err) {
    error.value = "Failed to save flavour: " + (err.response?.data?.message || err.message)
    console.error("Error saving flavour:", err)
  } finally {
    loading.value = false
  }
}

const editFlavour = (flavour) => {
  editMode.value = true
  newFlavour.value = {
    id: flavour.id,
    name: flavour.name,
  }
  window.scrollTo({ top: 0, behavior: "smooth" })
}

const cancelEdit = () => {
  resetForm()
}

const deleteFlavour = async (flavour) => {
  if (!confirm(`Delete flavour "${flavour.name}"?`)) return

  try {
    loading.value = true
    error.value = null
    successMessage.value = null

    await flavoursApi.delete(flavour.id)
    successMessage.value = "Flavour deleted successfully!"
    await loadFlavours()
  } catch (err) {
    error.value = "Failed to delete flavour: " + (err.response?.data?.message || err.message)
    console.error("Error deleting flavour:", err)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  editMode.value = false
  newFlavour.value = {
    name: "",
  }
}
</script>

<style scoped>
</style>
