<template>
  <div class="container mt-4 mb-5">
    <div class="card admin-card">
      <div class="card-body">
        <div class="d-flex flex-wrap justify-content-between align-items-center mb-3">
          <h1 class="h4 mb-2">User Management</h1>

          <div class="d-flex gap-2">
            <button
              type="button"
              class="btn btn-sm btn-primary"
              @click="openCreateModal"
            >
              <i class="bi bi-plus-circle me-1"></i> Add User
            </button>
            <input
              v-model="search"
              type="text"
              class="form-control form-control-sm"
              placeholder="Search users..."
            />
            <select
              v-model="roleFilter"
              class="form-select form-select-sm"
            >
              <option value="">All roles</option>
              <option value="ROLE_ADMIN">Admin</option>
              <option value="ROLE_USER">Customer</option>
            </select>
          </div>
        </div>

        <div v-if="loading" class="text-center py-4">
          <div class="spinner-border" role="status">
            <span class="visually-hidden">Loading...</span>
          </div>
        </div>

        <div v-else class="table-responsive">
          <table class="table align-middle mb-0">
            <thead>
            <tr>
              <th scope="col">Profile</th>
              <th scope="col">Name</th>
              <th scope="col">Email</th>
              <th scope="col" class="text-center">Role</th>
              <th scope="col" class="text-center">Status</th>
              <th scope="col" class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="user in filteredUsers" :key="user.id">
              <td>
                <img
                  :src="getUserImage(user)"
                  :alt="user.firstName + ' ' + user.lastName"
                  class="rounded-circle"
                  style="width: 40px; height: 40px; object-fit: cover;"
                  @error="handleImageError"
                />
              </td>
              <td>{{ user.firstName }} {{ user.lastName }}</td>
              <td>{{ user.email }}</td>
              <td class="text-center">
                  <span
                    class="badge"
                    :class="user.role === 'ROLE_ADMIN' ? 'bg-danger-subtle text-danger' : 'bg-secondary-subtle text-secondary'"
                  >
                    {{ user.role === 'ROLE_ADMIN' ? 'Admin' : 'Customer' }}
                  </span>
              </td>
              <td class="text-center">
                  <span
                    class="badge"
                    :class="user.active ? 'bg-success-subtle text-success' : 'bg-warning-subtle text-warning'"
                  >
                    {{ user.active ? 'Active' : 'Blocked' }}
                  </span>
              </td>
              <td class="text-end">
                <button
                  type="button"
                  class="btn btn-sm btn-outline-secondary me-1"
                  @click="editUser(user)"
                >
                  Edit
                </button>
                <button
                  type="button"
                  class="btn btn-sm me-1"
                  :class="user.active ? 'btn-outline-warning' : 'btn-outline-success'"
                  @click="toggleActive(user)"
                >
                  {{ user.active ? 'Block' : 'Unblock' }}
                </button>
                <button
                  type="button"
                  class="btn btn-sm btn-outline-danger"
                  @click="deleteUser(user)"
                >
                  Delete
                </button>
              </td>
            </tr>
            <tr v-if="filteredUsers.length === 0">
              <td colspan="6" class="text-center text-muted py-4">
                No users found.
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Create/Edit User Modal -->
    <div class="modal fade" ref="userModalEl" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">{{ isEditing ? 'Edit User' : 'Create User' }}</h5>
            <button type="button" class="btn-close" @click="closeModal" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="saveUser">
              <div class="mb-3 text-center">
                <img
                  :src="getFormImage()"
                  alt="Profile"
                  class="rounded-circle mb-2"
                  style="width: 100px; height: 100px; object-fit: cover;"
                  @error="handleImageError"
                />
                <div>
                  <input type="file" ref="fileInput" accept="image/*" @change="handleFileUpload" class="d-none" />
                  <button type="button" class="btn btn-sm btn-outline-secondary" @click="$refs.fileInput.click()" :disabled="uploading">
                    <span v-if="uploading" class="spinner-border spinner-border-sm me-1"></span>
                    {{ uploading ? 'Uploading...' : 'Upload Picture' }}
                  </button>
                </div>
              </div>

              <div class="row">
                <div class="col-md-6 mb-3">
                  <label for="firstName" class="form-label">First Name *</label>
                  <input id="firstName" v-model="formData.firstName" type="text" class="form-control" required />
                </div>
                <div class="col-md-6 mb-3">
                  <label for="lastName" class="form-label">Last Name *</label>
                  <input id="lastName" v-model="formData.lastName" type="text" class="form-control" required />
                </div>
              </div>

              <div class="mb-3">
                <label for="username" class="form-label">Username *</label>
                <input id="username" v-model="formData.username" type="text" class="form-control" required />
              </div>

              <div class="mb-3">
                <label for="email" class="form-label">Email *</label>
                <input id="email" v-model="formData.email" type="email" class="form-control" required />
              </div>

              <div class="mb-3">
                <label for="salutation" class="form-label">Salutation</label>
                <select id="salutation" v-model="formData.salutation" class="form-select">
                  <option value="">Select...</option>
                  <option value="MALE">Mr</option>
                  <option value="FEMALE">Ms</option>
                  <option value="DIVERSE">Diverse</option>
                </select>
              </div>

              <div class="mb-3">
                <label for="role" class="form-label">Role *</label>
                <select id="role" v-model="formData.role" class="form-select" required>
                  <option value="ROLE_USER">Customer</option>
                  <option value="ROLE_ADMIN">Admin</option>
                </select>
              </div>

              <div v-if="!isEditing" class="mb-3">
                <label for="password" class="form-label">Password</label>
                <input id="password" v-model="formData.password" type="password" class="form-control" placeholder="Leave empty for default password" />
                <small class="text-muted">Default: ChangeMe123!</small>
              </div>

              <div class="form-check mb-3">
                <input id="active" v-model="formData.active" type="checkbox" class="form-check-input" />
                <label for="active" class="form-check-label">Active</label>
              </div>

              <div v-if="errorMessage" class="alert alert-danger">{{ errorMessage }}</div>

              <div class="d-flex justify-content-end gap-2">
                <button type="button" class="btn btn-secondary" @click="closeModal">Cancel</button>
                <button type="submit" class="btn btn-primary" :disabled="saving">
                  <span v-if="saving" class="spinner-border spinner-border-sm me-2"></span>
                  {{ isEditing ? 'Update' : 'Create' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from "vue";
import { users as usersApi, profile } from "@/api/users";
import { Modal } from "bootstrap";

const search = ref("");
const roleFilter = ref("");
const loading = ref(false);
const saving = ref(false);
const uploading = ref(false);
const users = ref([]);
const defaultAvatar = "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100'%3E%3Crect width='100' height='100' fill='%23f0f0f0'/%3E%3Ctext x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' font-family='Arial, sans-serif' font-size='14' fill='%23999'%3ENo Image%3C/text%3E%3C/svg%3E";

const userModalEl = ref(null);
let userModalInstance = null;

const isEditing = ref(false);
const formData = ref({
  id: null,
  firstName: "",
  lastName: "",
  username: "",
  email: "",
  salutation: "",
  role: "ROLE_USER",
  password: "",
  active: true,
  imageId: null,
});

const errorMessage = ref("");
const fileInput = ref(null);

const filteredUsers = computed(() => {
  return users.value.filter((u) => {
    const fullName = `${u.firstName} ${u.lastName}`.toLowerCase();
    const matchesSearch =
      !search.value ||
      fullName.includes(search.value.toLowerCase()) ||
      u.email.toLowerCase().includes(search.value.toLowerCase()) ||
      u.username.toLowerCase().includes(search.value.toLowerCase());

    const matchesRole = !roleFilter.value || u.role === roleFilter.value;

    return matchesSearch && matchesRole;
  });
});

function getUserImage(user) {
  if (user.imageId) {
    return usersApi.getImageUrl(user.id);
  }
  return defaultAvatar;
}

function getFormImage() {
  if (formData.value.imageId && formData.value.id) {
    return usersApi.getImageUrl(formData.value.id);
  }
  return defaultAvatar;
}

function handleImageError(event) {
  event.target.src = defaultAvatar;
}

async function loadUsers() {
  loading.value = true;
  try {
    users.value = await usersApi.getAll();
  } catch (err) {
    console.error("Failed to load users:", err);
    errorMessage.value = "Failed to load users: " + (err.response?.data?.message || err.message);
  } finally {
    loading.value = false;
  }
}

function openCreateModal() {
  isEditing.value = false;
  formData.value = {
    id: null,
    firstName: "",
    lastName: "",
    username: "",
    email: "",
    salutation: "",
    role: "ROLE_USER",
    password: "",
    active: true,
    imageId: null,
  };
  errorMessage.value = "";
  ensureModal();
  userModalInstance?.show();
}

function editUser(user) {
  isEditing.value = true;
  formData.value = {
    id: user.id,
    firstName: user.firstName,
    lastName: user.lastName,
    username: user.username,
    email: user.email,
    salutation: user.salutation || "",
    role: user.role,
    password: "",
    active: user.active,
    imageId: user.imageId || null,
  };
  errorMessage.value = "";
  ensureModal();
  userModalInstance?.show();
}

async function handleFileUpload(event) {
  const file = event.target.files[0];
  if (!file) return;

  uploading.value = true;
  try {
    const response = await profile.uploadImage(file);
    if (response.status === "success") {
      formData.value.imageId = response.imageId;
    }
  } catch (err) {
    console.error("Failed to upload image:", err);
    errorMessage.value = "Failed to upload image: " + (err.response?.data?.message || err.message);
  } finally {
    uploading.value = false;
  }
}

async function saveUser() {
  errorMessage.value = "";
  saving.value = true;

  try {
    if (isEditing.value) {
      await usersApi.update(formData.value.id, formData.value);
    } else {
      await usersApi.create(formData.value);
    }
    await loadUsers();
    closeModal();
  } catch (err) {
    console.error("Failed to save user:", err);
    errorMessage.value = err.response?.data?.message || err.message || "Failed to save user";
  } finally {
    saving.value = false;
  }
}

async function toggleActive(user) {
  try {
    await usersApi.toggleActive(user.id);
    await loadUsers();
  } catch (err) {
    console.error("Failed to toggle user status:", err);
    errorMessage.value = "Failed to toggle user status: " + (err.response?.data?.message || err.message);
  }
}

async function deleteUser(user) {
  if (!confirm(`Are you sure you want to delete ${user.firstName} ${user.lastName}?`)) {
    return;
  }

  try {
    await usersApi.delete(user.id);
    await loadUsers();
  } catch (err) {
    console.error("Failed to delete user:", err);
    errorMessage.value = "Failed to delete user: " + (err.response?.data?.message || err.message);
  }
}

function ensureModal() {
  if (!userModalInstance && userModalEl.value) {
    userModalInstance = new Modal(userModalEl.value, {
      backdrop: true,
      keyboard: true,
      focus: true,
    });
  }
}

function closeModal() {
  userModalInstance?.hide();
}

onMounted(() => {
  loadUsers();
});

onBeforeUnmount(() => {
  userModalInstance?.dispose?.();
  userModalInstance = null;
});
</script>

<style scoped>
</style>
