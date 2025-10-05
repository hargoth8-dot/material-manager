import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiCatalog } from "../api/axios";
import { useAuth } from "../context/AuthContext";

const Login = () => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSubmitting(true);

    try {
      const res = await apiCatalog.post("/auth/login", { email, password });
      const accessToken = res.data.accessToken;

      // Stocker le token dans le contexte et localStorage
      login(accessToken);

      // Redirection immédiate vers la page d’accueil
      navigate("/materials", { replace: true });
    } catch (e) {
      console.error("Erreur de login:", e);
      setError("Erreur de connexion. Vérifie l’email/mot de passe.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="container">
      <h2>Connexion</h2>
      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Email</label>
          <input
            placeholder="ex: user1@example.com"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            autoComplete="username"
          />
        </div>
        <div className="form-group">
          <label>Mot de passe</label>
          <input
            placeholder="Votre mot de passe"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            autoComplete="current-password"
          />
        </div>
        {error && <p className="form-error">{error}</p>}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? "Connexion..." : "Se connecter"}
        </button>
      </form>
    </div>
  );
};

export default Login;
