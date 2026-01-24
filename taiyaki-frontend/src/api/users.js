import { http } from "./http";
import { getSub } from "@/api/jwt.js";

export const profile = {
  async me() {
    const id = getSub();
    if (!id) throw new Error("No JWT subject (sub) found. Are you logged in?");

    const res = await http.get(`/api/users/${encodeURIComponent(id)}/profile`);
    return res.data.data;

  },
  async updateMe(payload) {
    const id = getSub();
    if (!id) throw new Error("No JWT subject (sub) found. Are you logged in?");
    const res = await http.put(`/api/users/${encodeURIComponent(id)}/profile`, payload);
    return res.data.data;
  },
  async uploadImage(file) {
    const formData = new FormData();
    formData.append("file", file);
    const res = await http.post("/api/users/image", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
    return res.data;
  },
};

export const users = {
  async getAll() {
    const res = await http.get("/api/users");
    return res.data;
  },
  async getById(id) {
    const res = await http.get(`/api/users/${encodeURIComponent(id)}`);
    return res.data;
  },
  async create(userData) {
    const res = await http.post("/api/users", userData);
    return res.data;
  },
  async update(id, userData) {
    const res = await http.put(`/api/users/${encodeURIComponent(id)}`, userData);
    return res.data;
  },
  async delete(id) {
    const res = await http.delete(`/api/users/${encodeURIComponent(id)}`);
    return res.data;
  },
  async toggleActive(id) {
    const res = await http.patch(`/api/users/${encodeURIComponent(id)}/toggle-active`);
    return res.data;
  },
  getImageUrl(id) {
    return `${http.defaults.baseURL}/api/users/${encodeURIComponent(id)}/image`;
  },
};
