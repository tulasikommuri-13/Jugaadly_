import api from "./client";
import { ENDPOINTS } from "../constants/endpoints";

export const profileApi = {
  update: async (payload) => (await api.put(ENDPOINTS.PROFILE, payload)).data,
  deactivate: async () => api.delete(ENDPOINTS.PROFILE),
  getBusiness: async () => (await api.get(ENDPOINTS.BUSINESS_PROFILE)).data,
  saveBusiness: async (payload) =>
    (await api.put(ENDPOINTS.BUSINESS_PROFILE, payload)).data,
};
