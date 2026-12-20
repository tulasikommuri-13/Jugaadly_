
import { useEffect, useState } from "react";
import { AuthContext } from "./AuthContext";
import { authApi } from "../api/authApi";

import {
  getAccessToken,
  setAccessToken,
  clearAccessToken,
} from "../api/client";

export default function AuthProvider({ children }) {

  const [user, setUser] = useState(null);

  const [token, setToken] = useState(getAccessToken);

  const [loading, setLoading] = useState(
    Boolean(getAccessToken())
  );

  // Restore the session after page refresh
  useEffect(() => {

    const savedToken = getAccessToken();
    let active = true;

    if (savedToken) {
      authApi.getProfile()
        .then((profile) => {
          if (active && getAccessToken() === savedToken) {
            setUser(profile);
          }
        })
        .catch(() => {
          if (active && getAccessToken() === savedToken) {
            clearAccessToken();
            setToken(null);
            setUser(null);
          }
        })
        .finally(() => {
          if (active) {
            setLoading(false);
          }
        });
    }

    return () => {
      active = false;
    };

  }, []);

  // Handle expired JWT
  useEffect(() => {

    const handleExpiration = () => {
      setUser(null);
      setToken(null);
      setLoading(false);
    };

    window.addEventListener(
      "jugaadly:auth-expired",
      handleExpiration
    );

    return () => {
      window.removeEventListener(
        "jugaadly:auth-expired",
        handleExpiration
      );
    };

  }, []);

  // Register a common user
  const register = async (userData) => {
    return await authApi.register(userData);
  };

  // Login and retrieve authenticated profile
  const login = async (credentials) => {

    const response = await authApi.login(credentials);

    const accessToken =
      response.accessToken || response.token;

    if (!accessToken) {
      throw new Error("Access token not received.");
    }

    setAccessToken(accessToken, response.expiresInSeconds);

    try {
      const profile = await authApi.getProfile();

      setUser(profile);
      setToken(accessToken);

      return profile;

    } catch (error) {
      clearAccessToken();
      setUser(null);
      setToken(null);

      throw error;
    }
  };

  // Exchange a Google ID token for a Jugaadly JWT, then load the same profile
  // used by password login so both methods establish an identical session.
  const googleLogin = async (idToken) => {
    const response = await authApi.googleLogin(idToken);
    const accessToken = response.accessToken || response.token;

    if (!accessToken) {
      throw new Error("Access token not received.");
    }

    setAccessToken(accessToken, response.expiresInSeconds);

    try {
      const profile = await authApi.getProfile();
      setUser(profile);
      setToken(accessToken);
      return profile;
    } catch (error) {
      clearAccessToken();
      setUser(null);
      setToken(null);
      throw error;
    }
  };

  // Logout
  const logout = () => {
    clearAccessToken();
    setToken(null);
    setUser(null);
  };

  const value = {
    user,
    token,
    loading,
    isAuthenticated: Boolean(user && token),
    register,
    login,
    googleLogin,
    logout,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}
