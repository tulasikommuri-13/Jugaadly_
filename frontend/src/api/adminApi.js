import api from "./client";

export const adminApi = {
  overview: async () => (await api.get("/api/admin/overview")).data,
  issues: async (params = {}) => (await api.get("/api/admin/issues", { params })).data,
  decideIssue: async (id, payload) =>
    (await api.patch(`/api/admin/issues/${id}`, payload)).data,
  issueEvidence: async (id) =>
    (await api.get(`/api/admin/issues/${id}/evidence`, { headers: { "Cache-Control": "no-store" } })).data,
  listings: async (params = {}) => (await api.get("/api/admin/listings", { params })).data,
  flags: async (params = {}) => (await api.get("/api/admin/flags", { params })).data,
  updateFlag: async (id, payload) =>
    (await api.patch(`/api/admin/flags/${id}`, payload)).data,
  flagEvidence: async (id) =>
    (await api.get(`/api/admin/flags/${id}/evidence`, { headers: { "Cache-Control": "no-store" } })).data,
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
