import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiCatalog } from "../api/axios";
import Swal from "sweetalert2";

const MaterialForm = () => {
  const navigate = useNavigate();
  const [types, setTypes] = useState([]);
  const [form, setForm] = useState({
    name: "",
    typeId: "",
    description: "",
    location: "",
    available: true,
  });
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    apiCatalog
      .get("/types")
      .then((res) => setTypes(res.data))
      .catch((err) => {
        console.error("Erreur chargement types:", err);
        Swal.fire("Erreur", "Impossible de charger les types de matériel.", "error");
      });
  }, []);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const materialRes = await apiCatalog.post("/materials", {
        name: form.name,
        typeId: form.typeId,
        description: form.description,
        location: form.location,
        available: form.available,
      });

      const newMaterial = materialRes.data;

      if (file) {
        const formData = new FormData();
        formData.append("file", file);
        await apiCatalog.post(`/materials/${newMaterial.id}/image`, formData, {
          headers: { "Content-Type": "multipart/form-data" },
        });
      }

      Swal.fire({
        icon: "success",
        title: "Succès",
        text: "Matériel ajouté avec succès !",
        timer: 2000,
        showConfirmButton: false,
      }).then(() => navigate("/materials"));
    } catch (err) {
      console.error("Erreur ajout matériel:", err);
      Swal.fire("Erreur", "Impossible d’ajouter le matériel.", "error");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h2>Ajouter un matériel</h2>

      <form onSubmit={handleSubmit}>
        <div>
          <label>Nom :</label>
          <input
            type="text"
            name="name"
            value={form.name}
            onChange={handleChange}
            required
          />
        </div>

        <div>
          <label>Type :</label>
          <select
            name="typeId"
            value={form.typeId}
            onChange={handleChange}
            required
          >
            <option value="">-- Choisir un type --</option>
            {types.map((t) => (
              <option key={t.id} value={t.id}>
                {t.name}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label>Description :</label>
          <textarea
            name="description"
            value={form.description}
            onChange={handleChange}
          />
        </div>

        <div>
          <label>Lieu de stockage :</label>
          <input
            type="text"
            name="location"
            value={form.location}
            onChange={handleChange}
          />
        </div>

        <div>
          <label>
            <input
              type="checkbox"
              name="available"
              checked={form.available}
              onChange={handleChange}
            />
            Disponible
          </label>
        </div>

        <div>
          <label>Image :</label>
          <input
            type="file"
            onChange={(e) => setFile(e.target.files[0])}
            accept="image/*"
          />
        </div>

        <button type="submit" disabled={loading} className="btn btn-primary">
          {loading ? "Enregistrement..." : "Ajouter"}
        </button>
      </form>
    </div>
  );
};

export default MaterialForm;
