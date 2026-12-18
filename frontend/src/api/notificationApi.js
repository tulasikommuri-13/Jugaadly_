import api from "./client";

export const notificationApi = {
  mine: async () => (await api.get("/api/notifications")).data,
  markRead: async (id) =>
    (await api.patch(`/api/notifications/${id}/read`)).data,
};
