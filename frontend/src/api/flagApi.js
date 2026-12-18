import api from "./client";

export const flagApi = {
  create: async (listingId, payload) =>
    (await api.post(`/api/material-listings/${listingId}/flags`, payload)).data,
};
