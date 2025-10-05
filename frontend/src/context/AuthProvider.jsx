import React, { useEffect, useMemo, useState } from "react";
import { AuthContext } from "./AuthContext";
import { apiCatalog } from "../api/axios";

/**
 * Fournit user/token à toute l’app avec persistance locale.
 * Compatible avec useAuth() depuis AuthContext.
 */
export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem("accessToken"));
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;

    async function hydrate() {
      if (token) {
        // Persistance immédiate pour les onglets / reload
        localStorage.setItem("accessToken", token);
        try {
          const res = await apiCatalog.get("/profile/me");
          if (!cancelled) {
            setUser(res.data);
          }
        } catch (err) {
          console.warn("⚠️ Hydratation échouée :", err);
          if (!cancelled) {
            // On garde un état propre : suppression token + user null
            localStorage.removeItem("accessToken");
            setToken(null);
            setUser(null);
          }
        } finally {
          if (!cancelled) setLoading(false);
        }
      } else {
        // Pas de token → session vide
        localStorage.removeItem("accessToken");
        setUser(null);
        setLoading(false);
      }
    }

    hydrate();
    return () => {
      cancelled = true;
    };
  }, [token]);

  const login = (jwt) => {
    localStorage.setItem("accessToken", jwt);
    setToken(jwt);
  };

  const logout = () => {
    localStorage.removeItem("accessToken");
    setToken(null);
    setUser(null);
  };

  const value = useMemo(
    () => ({
      user,
      setUser,
      token,
      setToken,
      login,
      logout,
      loading,
      isAuthenticated: !!token && !!user,
    }),
    [user, token, loading]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
