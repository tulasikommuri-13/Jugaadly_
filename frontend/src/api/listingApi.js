import api from "./client";
import { ENDPOINTS } from "../constants/endpoints";

export const listingApi = {
  categories: async () => (await api.get(ENDPOINTS.CATEGORIES)).data,
  search: async (params) => (await api.get(ENDPOINTS.LISTINGS, { params })).data,
  get: async (id) => (await api.get(ENDPOINTS.LISTING(id))).data,
  create: async (payload) => (await api.post(ENDPOINTS.LISTINGS, payload)).data,
  update: async (id, payload) =>
    (await api.put(ENDPOINTS.LISTING(id), payload)).data,
  deactivate: async (id) => api.patch(ENDPOINTS.DEACTIVATE_LISTING(id)),
  mine: async (params) =>
    (await api.get(ENDPOINTS.MY_LISTINGS, { params })).data,
};
