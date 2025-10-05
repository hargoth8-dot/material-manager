import React from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const Home = () => {
  const { user } = useAuth();

  return (
    <div className="container">
      <h1>Bienvenue dans le Gestionnaire de Matériel</h1>
      <p>Gérez les équipements du club (ajout, édition, disponibilité, images).</p>

      {user ? (
        <div className="form-actions">
          <Link to="/materials" className="btn btn-primary">Voir les matériels</Link>
          <Link to="/profile" className="btn btn-secondary">Mon profil</Link>
        </div>
      ) : (
        <div className="form-actions">
          <Link to="/login" className="btn btn-primary">Se connecter</Link>
          <Link to="/register" className="btn btn-secondary">Créer un compte</Link>
        </div>
      )}
    </div>
  );
};

export default Home;
