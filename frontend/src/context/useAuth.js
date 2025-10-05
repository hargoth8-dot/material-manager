import { useContext } from "react";
import { AuthContext } from "./AuthContext";

// Hook personnalisé pour consommer le contexte
export const useAuth = () => useContext(AuthContext);
