import React from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const normalize = (roles = []) =>
  roles.map((r) => (r && r.startsWith("ROLE_") ? r : `ROLE_${r}`));

export default function ProtectedRoute({ roles = [], children }) {
  const { user, token, loading } = useAuth();
  const location = useLocation();

  // 1️⃣ Attendre la fin de l’hydratation
  if (loading) {
    return <div style={{ padding: 24 }}>Chargement…</div>;
  }

  // 2️⃣ Si pas de token, rediriger vers login
  if (!token) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  // 3️⃣ Si pas de rôles requis → accès libre
  if (!roles.length) return children;

  // 4️⃣ Vérifier les rôles
  const required = new Set(normalize(roles));
  const actual = new Set(normalize(user?.roles || []));
  const allowed = [...required].some((r) => actual.has(r));

  if (!allowed) {
    // Pas de droit → on ne déconnecte pas, mais on redirige gentiment
    return <Navigate to="/materials" replace />;
  }

  return children;
}
