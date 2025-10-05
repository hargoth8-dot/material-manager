-- V2: tables material_types & materials + index + types init

CREATE TABLE IF NOT EXISTS material_types (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL UNIQUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Types init (en minuscules)
INSERT IGNORE INTO material_types(name) VALUES
  ('décor'), ('tapis'), ('table'), ('terrain'), ('marqueurs');

CREATE TABLE IF NOT EXISTS materials (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  owner_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  type_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  description TEXT NULL,
  image_url VARCHAR(255) NULL,
  storage_location VARCHAR(150) NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_material_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_material_type FOREIGN KEY (type_id) REFERENCES material_types(id)
);

-- Index utiles (⚠️ MySQL ne supporte pas IF NOT EXISTS ici)
CREATE INDEX idx_materials_name ON materials(name);
CREATE INDEX idx_materials_available_type ON materials(available, type_id);
CREATE INDEX idx_materials_owner ON materials(owner_id);
CREATE INDEX idx_materials_storage ON materials(storage_location);
