import React from "react";
import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Materials from "./pages/Materials";
import MaterialDetails from "./pages/MaterialDetails";
import MaterialEdit from "./pages/MaterialEdit";
import Profile from "./pages/Profile";
import Home from "./pages/Home";
import ProtectedRoute from "./components/ProtectedRoute";
import MaterialForm from "./pages/MaterialForm";
import NotFound from "./pages/NotFound";

function App() {
  return (
    <div>
      <Navbar />
      <Routes>
        {/* Accueil */}
        <Route path="/" element={<Home />} />

        {/* Publiques */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        {/* Protégées */}
        <Route
          path="/materials"
          element={
            <ProtectedRoute roles={["ROLE_USER", "ROLE_ADMIN"]}>
              <Materials />
            </ProtectedRoute>
          }
        />
        <Route
          path="/materials/add"
          element={
            <ProtectedRoute roles={["ROLE_ADMIN"]}>
              <MaterialForm />
            </ProtectedRoute>
          }
        />
        <Route
          path="/materials/:id"
          element={
            <ProtectedRoute roles={["ROLE_USER", "ROLE_ADMIN"]}>
              <MaterialDetails />
            </ProtectedRoute>
          }
        />
        <Route
          path="/materials/:id/edit"
          element={
            <ProtectedRoute roles={["ROLE_USER", "ROLE_ADMIN"]}>
              <MaterialEdit />
            </ProtectedRoute>
          }
        />
        <Route
          path="/profile"
          element={
            <ProtectedRoute roles={["ROLE_USER", "ROLE_ADMIN"]}>
              <Profile />
            </ProtectedRoute>
          }
        />

        {/* Fallback */}
        <Route path="*" element={<NotFound />} />
      </Routes>
    </div>
  );
}

export default App;
