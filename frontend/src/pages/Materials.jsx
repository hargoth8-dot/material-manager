import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiCatalog } from "../api/axios";
import Swal from "sweetalert2";

const Materials = () => {
  const [materials, setMaterials] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchData = async () => {
      try {
        const res = await apiCatalog.get("/materials");
        setMaterials(res.data.content || res.data); // support pagination Spring
      } catch (err) {
        console.error("Erreur chargement matériels:", err);
        setError("Impossible de charger les matériels.");
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const handleDelete = async (id) => {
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
          setMaterials((prev) => prev.filter((m) => m.id !== id));
          Swal.fire("Supprimé !", "Le matériel a été supprimé.", "success");
        } catch (err) {
          console.error("Erreur suppression matériel:", err);
          Swal.fire("Erreur", "Impossible de supprimer ce matériel.", "error");
        }
      }
    });
  };

  if (loading) return <p>Chargement...</p>;
  if (error) return <p style={{ color: "red" }}>{error}</p>;

  return (
    <div className="table-container">
      <h2>Liste des matériels</h2>

      {/* ✅ Correction du chemin vers /materials/add */}
      <Link to="/materials/add">
        <button className="btn btn-primary">➕ Ajouter un matériel</button>
      </Link>

      <table>
        <thead>
          <tr>
            <th>Nom</th>
            <th>Type</th>
            <th>Lieu</th>
            <th>Dispo</th>
            <th>Propriétaire</th>
            <th className="actions">Actions</th>
          </tr>
        </thead>
        <tbody>
          {materials.map((mat) => (
            <tr key={mat.id}>
              <td>{mat.name}</td>
              <td>{mat.type?.name || "N/A"}</td>
              <td>{mat.location || "Non défini"}</td>
              <td>{mat.available ? "✅" : "❌"}</td>
              <td>{mat.owner?.email || "N/A"}</td>
              <td className="actions">
                <Link to={`/materials/${mat.id}`}>
                  <button className="btn btn-secondary">👁 Voir</button>
                </Link>
                <Link to={`/materials/${mat.id}/edit`}>
                  <button className="btn btn-warning">✏ Modifier</button>
                </Link>
                <button
                  onClick={() => handleDelete(mat.id)}
                  className="btn btn-danger"
                >
                  🗑 Supprimer
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default Materials;
