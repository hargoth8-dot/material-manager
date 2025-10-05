import React, { useEffect, useState } from "react";
import { useParams, useNavigate, Link } from "react-router-dom";
import { apiCatalog } from "../api/axios";
import Swal from "sweetalert2";

const MaterialEdit = () => {
  const { id } = useParams();
  const navigate = useNavigate();

  const [material, setMaterial] = useState({
    name: "",
    description: "",
    location: "",
    available: true,
    type: null,
  });
  const [types, setTypes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [matRes, typeRes] = await Promise.all([
          apiCatalog.get(`/materials/${id}`),
          apiCatalog.get("/types"),
        ]);
        setMaterial(matRes.data);
        setTypes(typeRes.data);
      } catch (err) {
        console.error("Erreur chargement matériel ou types:", err);
        Swal.fire("Erreur", "Impossible de charger le matériel.", "error");
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [id]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setMaterial((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await apiCatalog.put(`/materials/${id}`, material);
      Swal.fire("Succès", "Matériel mis à jour avec succès.", "success");
      navigate(`/materials/${id}`);
    } catch (err) {
      console.error("Erreur mise à jour matériel:", err);
      Swal.fire("Erreur", "Impossible de mettre à jour ce matériel.", "error");
    }
  };

  if (loading) return <p>Chargement...</p>;

  return (
    <div className="form-container">
      <h2>Modifier le matériel</h2>
      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Nom</label>
          <input
            type="text"
            name="name"
            value={material.name}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Description</label>
          <textarea
            name="description"
            value={material.description || ""}
            onChange={handleChange}
          />
        </div>

        <div className="form-group">
          <label>Lieu de stockage</label>
          <input
            type="text"
            name="location"
            value={material.location || ""}
            onChange={handleChange}
          />
        </div>

        <div className="form-group">
          <label>Type</label>
          <select
            name="type"
            value={material.type?.id || ""}
            onChange={(e) =>
              setMaterial((prev) => ({
                ...prev,
                type: types.find((t) => t.id === parseInt(e.target.value)),
              }))
            }
          >
            <option value="">-- Choisir un type --</option>
            {types.map((t) => (
              <option key={t.id} value={t.id}>
                {t.name}
              </option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label>Disponibilité</label>
          <select
            name="available"
            value={material.available}
            onChange={(e) =>
              setMaterial((prev) => ({
                ...prev,
                available: e.target.value === "true",
              }))
            }
          >
            <option value="true">Disponible</option>
            <option value="false">Indisponible</option>
          </select>
        </div>

        <div className="form-actions">
          <button type="submit" className="btn btn-primary">
            💾 Sauvegarder
          </button>
          <Link to={`/materials/${id}`}>
            <button type="button" className="btn btn-secondary">
              ← Annuler
            </button>
          </Link>
        </div>
      </form>
    </div>
  );
};

export default MaterialEdit;
