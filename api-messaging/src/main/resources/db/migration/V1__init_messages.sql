CREATE TABLE IF NOT EXISTS messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sender_id BIGINT,
  recipient_id BIGINT,
  subject VARCHAR(120) NOT NULL,
  content TEXT NOT NULL,
  sent_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  read_at DATETIME NULL,
  deleted_by_sender BOOLEAN DEFAULT FALSE,
  deleted_by_recipient BOOLEAN DEFAULT FALSE,
  INDEX idx_sender (sender_id, sent_at),
  INDEX idx_recipient (recipient_id, sent_at)
) ENGINE=InnoDB;
