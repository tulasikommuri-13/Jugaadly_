import api from "./client";

export const flagApi = {
  create: async (listingId, payload, evidence) => {
    if (!evidence) return (await api.post(`/api/material-listings/${listingId}/flags`, payload)).data;
    const form = new FormData();
    form.append("data", new Blob([JSON.stringify(payload)], { type: "application/json" }));
    form.append("evidence", evidence);
    return (await api.post(`/api/material-listings/${listingId}/flags`, form)).data;
  },
  mine: async () => (await api.get("/api/flags/mine")).data,
  evidence: async (id) => (await api.get(`/api/flags/${id}/evidence`, { headers: { "Cache-Control": "no-store" } })).data,
};
