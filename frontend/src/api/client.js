
import axios from "axios";
import { ENDPOINTS } from "../constants/endpoints";

const TOKEN_KEY = "jugaadly_access_token";

export const getAccessToken = () => {
  return sessionStorage.getItem(TOKEN_KEY);
};

export const setAccessToken = (token) => {
  sessionStorage.setItem(TOKEN_KEY, token);
};

export const clearAccessToken = () => {
  sessionStorage.removeItem(TOKEN_KEY);
};

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 30000,
});

// Attach JWT to protected API requests
api.interceptors.request.use(
  (config) => {
    const token = getAccessToken();

    const isPublic =
      config.url === ENDPOINTS.LOGIN ||
      config.url === ENDPOINTS.REGISTER;

    if (token && !isPublic) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Handle authentication expiry
api.interceptors.response.use(
  (response) => response,

  (error) => {
    const token = getAccessToken();

    const sentToken =
      error.config?.headers?.Authorization;

    if (
      error.response?.status === 401 &&
      token &&
      sentToken === `Bearer ${token}`
    ) {
      clearAccessToken();

      window.dispatchEvent(
        new Event("jugaadly:auth-expired")
      );
    }

    return Promise.reject(error);
  }
);

export default api;
