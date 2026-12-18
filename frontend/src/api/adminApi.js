import api from "./client";

export const adminApi = {
  listings: async (params = {}) => (await api.get("/api/admin/listings", { params })).data,
  flags: async (params = {}) => (await api.get("/api/admin/flags", { params })).data,
  updateFlag: async (id, status) =>
    (await api.patch(`/api/admin/flags/${id}`, { status })).data,
  moderateListing: async (id, payload) =>
    (await api.post(`/api/admin/listings/${id}/moderation-actions`, payload)).data,
  moderationHistory: async (id) =>
    (await api.get(`/api/admin/listings/${id}/moderation-actions`)).data,
  disputes: async () => (await api.get("/api/admin/disputes")).data,
  resolveDispute: async (id, payload) =>
    (await api.post(`/api/admin/exchanges/${id}/resolutions`, payload)).data,
  circularity: async (params = {}) =>
    (await api.get("/api/reports/circularity", { params })).data,
};
