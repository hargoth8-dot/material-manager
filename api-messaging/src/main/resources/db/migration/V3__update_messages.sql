-- V3__update_messages.sql
-- Améliorations de la table messages :
-- - Ajout de clés étrangères pour l’intégrité
-- - Ajout d’index pour améliorer les performances

-- Ajouter les contraintes FK vers la table users
ALTER TABLE messages
    ADD CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_messages_recipient FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE;

-- Créer des index pour accélérer les recherches inbox/sent
CREATE INDEX idx_messages_sender ON messages(sender_id);
CREATE INDEX idx_messages_recipient ON messages(recipient_id);
CREATE INDEX idx_messages_sent_at ON messages(sent_at);
