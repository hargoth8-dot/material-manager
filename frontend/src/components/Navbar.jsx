import React from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Swal from "sweetalert2";

const Navbar = () => {
  const { user, setToken } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    Swal.fire({
      title: "Se déconnecter ?",
      text: "Vous allez être déconnecté.",
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#d33",
      cancelButtonColor: "#3085d6",
      confirmButtonText: "Oui, déconnexion",
      cancelButtonText: "Annuler",
    }).then((result) => {
      if (result.isConfirmed) {
        setToken(null);
        navigate("/login");
      }
    });
  };

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-brand">
        Gestionnaire de Matériel
      </Link>

      <div className="navbar-links">
        {user ? (
          <>
            <Link to="/materials">Matériels</Link>
            <Link to="/profile">Profil ({user.email})</Link>
            <button onClick={handleLogout} className="btn btn-secondary">
              Déconnexion
            </button>
          </>
        ) : (
          <>
            <Link to="/login">Connexion</Link>
            <Link to="/register" className="btn btn-primary">
              Inscription
            </Link>
          </>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
