import api from "./client";

const base = (requestId) => `/api/exchange-requests/${requestId}/messages`;

export const chatApi = {
  history: async (requestId, params = {}) =>
    (await api.get(base(requestId), { params })).data,
  send: async (requestId, messageText) =>
    (await api.post(base(requestId), {
      clientMessageId: crypto.randomUUID(),
      messageText,
    })).data,
  markRead: async (requestId, messageId) =>
    (await api.patch(`${base(requestId)}/${messageId}/read`)).data,
};
