import React, { useEffect, useState } from "react";
import { apiCatalog } from "../api/axios";

const Profile = () => {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const res = await apiCatalog.get("/profile/me");
        setProfile(res.data);
      } catch (err) {
        console.error("Erreur lors du chargement du profil:", err);
        setError("Impossible de charger le profil.");
      } finally {
        setLoading(false);
      }
    };
    fetchProfile();
  }, []);

  if (loading) return <p>Chargement du profil...</p>;
  if (error) return <p style={{ color: "red" }}>{error}</p>;

  return (
    <div className="container">
      <h2>Mon Profil</h2>
      <div className="details-card">
        <p>
          <strong>Email :</strong> {profile.email}
        </p>
        <p>
          <strong>Rôles :</strong>{" "}
          {profile.roles && profile.roles.length > 0
            ? profile.roles.join(", ")
            : "Aucun rôle"}
        </p>
        <p>
          <strong>Date d’inscription :</strong>{" "}
          {profile.createdAt ? profile.createdAt : "N/A"}
        </p>
        <p>
          <strong>Dernière connexion :</strong>{" "}
          {profile.lastLogin ? profile.lastLogin : "N/A"}
        </p>
      </div>

      <h3>Mes 5 derniers matériels</h3>
      {profile.lastMaterials && profile.lastMaterials.length > 0 ? (
        <ul>
          {profile.lastMaterials.map((m) => (
            <li key={m.id}>
              <strong>{m.name}</strong> ({m.type})
            </li>
          ))}
        </ul>
      ) : (
        <p>Aucun matériel enregistré.</p>
      )}
    </div>
  );
};

export default Profile;
