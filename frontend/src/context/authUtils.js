const TOKEN_KEY = "accessToken";

// 🔹 Récupérer le token
export const getToken = () => {
  return localStorage.getItem(TOKEN_KEY);
};

// 🔹 Sauvegarder un token
export const saveToken = (token) => {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  }
};

// 🔹 Supprimer le token et forcer une déconnexion
export const clearAuth = () => {
  localStorage.removeItem(TOKEN_KEY);
};
