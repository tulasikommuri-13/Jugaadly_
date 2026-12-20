
export const ENDPOINTS = {

  // Authentication
  REGISTER: "/api/auth/register",
  LOGIN: "/api/auth/login",
  GOOGLE_LOGIN: "/api/auth/google",

  // User and business profile
  PROFILE: "/api/users/me",
  BUSINESS_PROFILE: "/api/business-profiles/me",

  // Categories and material listings
  CATEGORIES: "/api/categories",
  LISTINGS: "/api/material-listings",
  LISTING: (id) => `/api/material-listings/${id}`,
  MY_LISTINGS: "/api/listings/mine",
  DEACTIVATE_LISTING: (id) => `/api/material-listings/${id}/deactivate`,
  LISTING_IMAGES: (id) => `/api/material-listings/${id}/images`,
  DELETE_IMAGE: (id, imageId) =>
    `/api/material-listings/${id}/images/${imageId}`,

  // Requests and negotiation
  REQUEST_MATERIAL: (id) => `/api/material-listings/${id}/requests`,
  SENT_REQUESTS: "/api/requests/mine",
  RECEIVED_REQUESTS: "/api/listings/mine/requests",
  UPDATE_REQUEST: (id) => `/api/exchange-requests/${id}`,
  OFFERS: (id) => `/api/exchange-requests/${id}/offers`,
  OFFER_RESPONSE: (id, offerId) =>
    `/api/exchange-requests/${id}/offers/${offerId}/response`,

  // Real-time chat - Option B
  CHAT_MESSAGES: (id) => `/api/exchange-requests/${id}/messages`,
  CHAT_READ: (id, messageId) =>
    `/api/exchange-requests/${id}/messages/${messageId}/read`,

  // Exchanges
  MY_EXCHANGES: "/api/exchanges/mine",
  EXCHANGE: (id) => `/api/exchanges/${id}`,
  SCHEDULE_EXCHANGE: (id) => `/api/exchanges/${id}/schedule`,
  HANDOVER: (id) => `/api/exchanges/${id}/handover`,

  // Notifications
  NOTIFICATIONS: "/api/notifications",
  READ_NOTIFICATION: (id) => `/api/notifications/${id}/read`,

  // Moderation
  ADMIN_USERS: "/api/admin/users",
  REPORT_LISTING: (id) => `/api/material-listings/${id}/flags`,
  ADMIN_FLAGS: "/api/admin/flags",
  ADMIN_FLAG: (id) => `/api/admin/flags/${id}`,
  MODERATION_ACTIONS: (id) =>
    `/api/admin/listings/${id}/moderation-actions`,

  // Disputes
  ADMIN_DISPUTES: "/api/admin/disputes",
  DISPUTE_RESOLUTION: (id) =>
    `/api/admin/exchanges/${id}/resolutions`,

  // Circularity reports
  CIRCULARITY_REPORTS: "/api/reports/circularity",
};

export const WS_DESTINATION = "/user/queue/jugaadly.events";
