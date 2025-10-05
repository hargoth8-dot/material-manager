export const navigateToLogin = () => {
  // ⚡ Forcer la redirection client vers /login
  if (window.location.pathname !== "/login") {
    window.location.href = "/login";
  }
};
