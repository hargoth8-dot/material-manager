import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiCatalog } from "../api/axios";
import Swal from "sweetalert2";

function Register() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await apiCatalog.post("/auth/register", { email, password });

      Swal.fire({
        icon: "success",
        title: "Compte créé",
        text: "Votre compte a été créé avec succès. Vous pouvez vous connecter.",
        confirmButtonText: "Se connecter"
      }).then(() => navigate("/login"));
    } catch (err) {
      console.error("Erreur inscription:", err);
      Swal.fire({
        icon: "error",
        title: "Erreur",
        text: "Impossible de créer le compte (email déjà utilisé ?)."
      });
    }
  };

  return (
    <div className="container">
      <h2>Inscription</h2>
      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Email</label>
          <input
            type="email"
            placeholder="exemple@mail.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Mot de passe</label>
          <input
            type="password"
            placeholder="Mot de passe"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>

        <div className="form-actions">
          <button type="submit" className="btn btn-primary">
            S'inscrire
          </button>
        </div>
      </form>
    </div>
  );
}

export default Register;
