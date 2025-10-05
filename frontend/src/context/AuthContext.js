import { createContext, useContext } from "react";

/**
 * Contexte d'auth global.
 * Fichier volontairement en .js (pas de composant) pour éviter
 * l’avertissement Fast Refresh.
 */
export const AuthContext = createContext(null);

/** Hook pratique pour accéder au contexte */
export function useAuth() {
  return useContext(AuthContext);
}
