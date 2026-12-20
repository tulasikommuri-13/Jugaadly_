import api from "./client";

export const issueApi = {
  create: async (exchangeId, payload, evidence) => {
    if (!evidence) return (await api.post(`/api/exchanges/${exchangeId}/issues`, payload)).data;
    const form = new FormData();
    form.append("data", new Blob([JSON.stringify(payload)], { type: "application/json" }));
    form.append("evidence", evidence);
    return (await api.post(`/api/exchanges/${exchangeId}/issues`, form)).data;
  },
  forExchange: async (exchangeId) => (await api.get(`/api/exchanges/${exchangeId}/issues`)).data,
  mine: async () => (await api.get("/api/issues/mine")).data,
  evidence: async (exchangeId, issueId) =>
    (await api.get(`/api/exchanges/${exchangeId}/issues/${issueId}/evidence`, {
      headers: { "Cache-Control": "no-store" },
    })).data,
};
