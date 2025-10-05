import React, { useEffect, useState } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import { apiCatalog } from "../api/axios";
import { useAuth } from "../context/useAuth";
import Swal from "sweetalert2";

const MaterialDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [material, setMaterial] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchData = async () => {
      try {
        const res = await apiCatalog.get(`/materials/${id}`);
        setMaterial(res.data);
      } catch (err) {
        console.error("Erreur chargement matériel:", err);
        setError("Impossible de charger ce matériel.");
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [id]);

  const handleDelete = async () => {
    Swal.fire({
      title: "Supprimer ce matériel ?",
      text: "Cette action est irréversible.",
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#d33",
      cancelButtonColor: "#3085d6",
      confirmButtonText: "Oui, supprimer",
      cancelButtonText: "Annuler",
    }).then(async (result) => {
      if (result.isConfirmed) {
        try {
          await apiCatalog.delete(`/materials/${id}`);
          Swal.fire("Supprimé !", "Le matériel a été supprimé.", "success");
          navigate("/materials");
        } catch (err) {
          console.error("Erreur suppression matériel:", err);
          Swal.fire("Erreur", "Impossible de supprimer ce matériel.", "error");
        }
      }
    });
  };

  if (loading) return <p>Chargement...</p>;
  if (error) return <p style={{ color: "red" }}>{error}</p>;
  if (!material) return <p>Aucun matériel trouvé.</p>;

  const canManage =
    user &&
    (user.roles?.includes("ROLE_ADMIN") || user.id === material.owner?.id);

  return (
    <div className="details-container">
      <h2>Détails du matériel</h2>

      <div className="details-card">
        <p>
          <strong>Nom :</strong> {material.name}
        </p>
        <p>
          <strong>Type :</strong> {material.type?.name || "N/A"}
        </p>
        <p>
          <strong>Description :</strong>{" "}
          {material.description || "Pas de description"}
        </p>
        <p>
          <strong>Lieu de stockage :</strong>{" "}
          {material.location || "Non défini"}
        </p>
        <p>
          <strong>Disponibilité :</strong>{" "}
          {material.available ? "Oui" : "Non"}
        </p>
        <p>
          <strong>Propriétaire :</strong>{" "}
          {material.owner?.email || "N/A"}
        </p>

        {material.imageUrl && (
          <div className="image-container">
            <img
              src={material.imageUrl}
              alt={material.name}
              className="material-image"
            />
          </div>
        )}
      </div>

      <div className="form-actions">
        <Link to="/materials">
          <button className="btn btn-secondary">← Retour</button>
        </Link>

        {canManage && (
          <>
            <Link to={`/materials/${id}/edit`}>
              <button className="btn btn-warning">✏️ Modifier</button>
            </Link>
            <button onClick={handleDelete} className="btn btn-danger">
              🗑️ Supprimer
            </button>
          </>
        )}
      </div>
    </div>
  );
};

export default MaterialDetails;
