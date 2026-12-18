import api from "./client";
import { ENDPOINTS } from "../constants/endpoints";

export const workflowApi = {
  createRequest: async (listingId, payload) =>
    (await api.post(ENDPOINTS.REQUEST_MATERIAL(listingId), payload)).data,
  sentRequests: async () => (await api.get(ENDPOINTS.SENT_REQUESTS)).data,
  incomingRequests: async () =>
    (await api.get(ENDPOINTS.RECEIVED_REQUESTS)).data,
  offers: async (requestId) =>
    (await api.get(ENDPOINTS.OFFERS(requestId))).data,
  counterOffer: async (requestId, payload) =>
    (await api.post(ENDPOINTS.OFFERS(requestId), payload)).data,
  decideOffer: async (requestId, offerId, accept) =>
    (await api.post(ENDPOINTS.OFFER_RESPONSE(requestId, offerId), { accept })).data,
  exchanges: async () => (await api.get(ENDPOINTS.MY_EXCHANGES)).data,
  exchange: async (id) => (await api.get(ENDPOINTS.EXCHANGE(id))).data,
  schedule: async (id, payload) =>
    (await api.post(ENDPOINTS.SCHEDULE_EXCHANGE(id), payload)).data,
  handover: async (id, payload, proofFile) => {
    if (!proofFile) return (await api.post(ENDPOINTS.HANDOVER(id), payload)).data;
    const form = new FormData();
    form.append("data", new Blob([JSON.stringify({ ...payload, proofUrl:null })], { type:"application/json" }));
    form.append("file", proofFile);
    return (await api.post(ENDPOINTS.HANDOVER(id), form)).data;
  },
  handoverProof: async (id, role) =>
    (await api.get(`/api/exchanges/${id}/handover/proof/${role}`)).data,
  cancelExchange: async (id) => api.post(`/api/exchanges/${id}/cancel`),
};
