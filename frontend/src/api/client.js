
import axios from "axios";
import { ENDPOINTS } from "../constants/endpoints";

const TOKEN_KEY = "jugaadly_access_token";
const EXPIRY_KEY = "jugaadly_access_token_expires_at";

export const getAccessToken = () => {
  const token = sessionStorage.getItem(TOKEN_KEY);
  const expiresAt = Number(sessionStorage.getItem(EXPIRY_KEY) || 0);

  if (token && expiresAt && Date.now() >= expiresAt) {
    clearAccessToken();
    window.dispatchEvent(new Event("jugaadly:auth-expired"));
    return null;
  }

  return token;
};

export const setAccessToken = (token, expiresInSeconds) => {
  sessionStorage.setItem(TOKEN_KEY, token);
  if (Number.isFinite(expiresInSeconds) && expiresInSeconds > 0) {
    sessionStorage.setItem(
      EXPIRY_KEY,
      String(Date.now() + expiresInSeconds * 1000)
    );
  } else {
    sessionStorage.removeItem(EXPIRY_KEY);
  }
};

export const clearAccessToken = () => {
  sessionStorage.removeItem(TOKEN_KEY);
  sessionStorage.removeItem(EXPIRY_KEY);
};

const api = axios.create({
  // `.env.example` documents the override, but Vite does not load that file.
  // Keep local registration/login pointed at Spring Boot when no `.env` exists.
  baseURL: (import.meta.env.VITE_API_BASE_URL || "http://localhost:8080").replace(/\/$/, ""),
  timeout: 30000,
});

// Attach JWT to protected API requests
api.interceptors.request.use(
  (config) => {
    const token = getAccessToken();

    const isPublic =
      config.url === ENDPOINTS.LOGIN ||
      config.url === ENDPOINTS.REGISTER ||
      config.url === ENDPOINTS.GOOGLE_LOGIN;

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
