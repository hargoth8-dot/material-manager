import axios from "axios";
import { getToken, clearAuth } from "../context/authUtils";
import { navigateToLogin } from "../context/navigationUtils";

// --- API Catalog (auth, materials, types, profiles, etc.) ---
const apiCatalog = axios.create({
  baseURL: "http://localhost:8090/api",
  headers: { "Content-Type": "application/json" },
});

// --- API Messaging (messages internes) ---
const apiMessaging = axios.create({
  baseURL: "http://localhost:8081/api", // cohérence : toutes les routes commencent par /api
  headers: { "Content-Type": "application/json" },
});

// 🔹 Fonction d’attache des interceptors
const attachInterceptors = (instance) => {
  // --- Interceptor REQUEST ---
  instance.interceptors.request.use(
    (config) => {
      const token = getToken();
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    },
    (error) => Promise.reject(error)
  );

  // --- Interceptor RESPONSE ---
  instance.interceptors.response.use(
    (response) => response,
    (error) => {
      const status = error?.response?.status;

      if (status === 401) {
        // 🔸 401 = token expiré / invalide → on déconnecte
        console.warn("Token expiré ou invalide, déconnexion automatique.");
        clearAuth();
        navigateToLogin();
      } else if (status === 403) {
        // 🔸 403 = accès refusé → on affiche juste une alerte, sans déconnexion
        console.warn("Accès refusé (403). L'utilisateur n'a pas les droits nécessaires.");
      }

      return Promise.reject(error);
    }
  );
};

// Appliquer les interceptors aux deux instances
attachInterceptors(apiCatalog);
attachInterceptors(apiMessaging);

export { apiCatalog, apiMessaging };
