import api from "./client";
import { ENDPOINTS } from "../constants/endpoints";

export const authApi = {

  register: async (userData) => {
    const response = await api.post(
      ENDPOINTS.REGISTER,
      userData
    );

    return response.data;
  },

  login: async (credentials) => {
    const response = await api.post(
      ENDPOINTS.LOGIN,
      credentials
    );

    return response.data;
  },

  googleLogin: async (idToken) => {
    const response = await api.post(
      ENDPOINTS.GOOGLE_LOGIN,
      { idToken }
    );

    return response.data;
  },

  getProfile: async () => {
    const response = await api.get(ENDPOINTS.PROFILE);

    return response.data;
  },

};
