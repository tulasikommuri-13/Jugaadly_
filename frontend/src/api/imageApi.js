import api from "./client";

const path = (listingId) => `/api/material-listings/${listingId}/images`;

export const imageApi = {
  list: async (listingId) => (await api.get(path(listingId))).data,
  upload: async (listingId, file) => {
    const form = new FormData();
    form.append("file", file);
    return (await api.post(path(listingId), form)).data;
  },
  remove: async (listingId, imageId) =>
    api.delete(`${path(listingId)}/${imageId}`),
};
