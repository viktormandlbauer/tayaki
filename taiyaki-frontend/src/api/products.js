import { http } from "./http"

/**
 * Product API service
 */
export const products = {
  /**
   * Get all products
   * @returns {Promise<Array>} List of all products
   */
  async getAll() {
    const res = await http.get("/api/products")
    return res.data
  },

  /**
   * Get a single product by ID
   * @param {string} productId - The product UUID
   * @returns {Promise<Object>} Product details
   */
  async getById(productId) {
    const res = await http.get(`/api/products/${productId}`)
    return res.data
  },

  /**
   * Create a new product
   * @param {Object} productData - Product data (name, description, price, flavour)
   * @returns {Promise<Object>} Created product
   */
  async create(productData) {
    const res = await http.post("/api/products", productData)
    return res.data
  },

  /**
   * Update an existing product
   * @param {string} productId - The product UUID
   * @param {Object} productData - Updated product data
   * @returns {Promise<Object>} Updated product
   */
  async update(productId, productData) {
    const res = await http.put(`/api/products/${productId}`, productData)
    return res.data
  },

  /**
   * Delete a product
   * @param {string} productId - The product UUID
   * @returns {Promise<void>}
   */
  async delete(productId) {
    await http.delete(`/api/products/${productId}`)
  },

  /**
   * Upload an image for a product
   * @param {string} productId - The product UUID
   * @param {File} file - The image file to upload
   * @returns {Promise<Object>} Updated product with image
   */
  async uploadImage(productId, file) {
    const formData = new FormData()
    formData.append("file", file)
    formData.append("productId", productId)

    const res = await http.post("/api/products/image", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    })
    return res.data
  },

  /**
   * Get the image URL for a product
   * @param {string} productId - The product UUID
   * @returns {string} Image URL
   */
  getImageUrl(productId) {
    const baseURL = http.defaults.baseURL || ""
    return `${baseURL}/api/products/${productId}/image`
  },
}

/**
 * Flavour API service
 */
export const flavours = {
  /**
   * Get all flavours
   * @returns {Promise<Array>} List of all flavours
   */
  async getAll() {
    const res = await http.get("/api/products/flavours")
    return res.data
  },

  /**
   * Get a single flavour by ID
   * @param {string} flavourId - The flavour UUID
   * @returns {Promise<Object>} Flavour details
   */
  async getById(flavourId) {
    const res = await http.get(`/api/products/flavours/${flavourId}`)
    return res.data
  },

  /**
   * Create a new flavour
   * @param {Object} flavourData - Flavour data (name)
   * @returns {Promise<Object>} Created flavour
   */
  async create(flavourData) {
    const res = await http.post("/api/products/flavours", flavourData)
    return res.data
  },

  /**
   * Update an existing flavour
   * @param {string} flavourId - The flavour UUID
   * @param {Object} flavourData - Updated flavour data
   * @returns {Promise<Object>} Updated flavour
   */
  async update(flavourId, flavourData) {
    const res = await http.put(`/api/products/flavours/${flavourId}`, flavourData)
    return res.data
  },

  /**
   * Delete a flavour
   * @param {string} flavourId - The flavour UUID
   * @returns {Promise<void>}
   */
  async delete(flavourId) {
    await http.delete(`/api/products/flavours/${flavourId}`)
  },
}

/**
 * Review API service
 */
export const reviews = {
  /**
   * Get all reviews for a product
   * @param {string} productId - The product UUID
   * @returns {Promise<Array>} List of reviews
   */
  async getByProduct(productId) {
    const res = await http.get(`/api/products/review/${productId}`)
    return res.data
  },

  /**
   * Add a review to a product
   * @param {string} productId - The product UUID
   * @param {Object} reviewData - Review data (reviewTitle, reviewText)
   * @returns {Promise<Object>} Created review
   */
  async create(productId, reviewData) {
    const res = await http.post(`/api/products/review/${productId}`, reviewData)
    return res.data
  },

  /**
   * Update a review
   * @param {string} reviewId - The review UUID
   * @param {Object} reviewData - Updated review data
   * @returns {Promise<Object>} Updated review
   */
  async update(reviewId, reviewData) {
    const res = await http.put(`/api/products/review/${reviewId}`, reviewData)
    return res.data
  },

  /**
   * Delete a review
   * @param {string} reviewId - The review UUID
   * @returns {Promise<void>}
   */
  async delete(reviewId) {
    await http.delete(`/api/products/review/${reviewId}`)
  },

  /**
   * Upload an image for a review
   * @param {string} reviewId - The review UUID
   * @param {File} file - The image file to upload
   * @returns {Promise<Object>} Updated review with image
   */
  async uploadImage(reviewId, file) {
    const formData = new FormData()
    formData.append("file", file)

    const res = await http.post(`/api/products/review/${reviewId}/image`, formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    })
    return res.data
  },

  /**
   * Get the image URL for a review
   * @param {string} reviewId - The review UUID
   * @returns {string} Image URL
   */
  getImageUrl(reviewId) {
    const baseURL = http.defaults.baseURL || ""
    return `${baseURL}/api/products/review/${reviewId}/image`
  },
}
