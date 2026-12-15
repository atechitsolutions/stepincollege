CREATE TABLE consultation_sessions (
  id VARCHAR(36) NOT NULL,
  student_id BIGINT NOT NULL,
  faculty_id BIGINT NOT NULL,
  status ENUM('REQUESTED','ACTIVE_FREE','ACTIVE_PAID','PAYMENT_REQUIRED','COMPLETED','CANCELLED','EXPIRED','FAILED') NOT NULL DEFAULT 'REQUESTED',
  topic VARCHAR(180) NOT NULL,
  rate_paise BIGINT NOT NULL,
  requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  accepted_at TIMESTAMP NULL,
  free_ends_at TIMESTAMP NULL,
  paid_until TIMESTAMP NULL,
  ended_at TIMESTAMP NULL,
  paid_blocks SMALLINT NOT NULL DEFAULT 0,
  billed_paise BIGINT NOT NULL DEFAULT 0,
  platform_commission_paise BIGINT NOT NULL DEFAULT 0,
  faculty_earnings_paise BIGINT NOT NULL DEFAULT 0,
  version BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY ix_consult_student_history (student_id, requested_at),
  KEY ix_consult_faculty_queue (faculty_id, status, requested_at),
  CONSTRAINT fk_consult_student FOREIGN KEY (student_id) REFERENCES users(id),
  CONSTRAINT fk_consult_faculty FOREIGN KEY (faculty_id) REFERENCES users(id),
  CONSTRAINT chk_consult_rate CHECK (rate_paise >= 1000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE free_trial_records (
  id BIGINT NOT NULL AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  faculty_id BIGINT NOT NULL,
  consultation_id VARCHAR(36) NOT NULL,
  consumed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_free_trial_pair (student_id, faculty_id),
  UNIQUE KEY uq_free_trial_consultation (consultation_id),
  CONSTRAINT fk_trial_student FOREIGN KEY (student_id) REFERENCES users(id),
  CONSTRAINT fk_trial_faculty FOREIGN KEY (faculty_id) REFERENCES users(id),
  CONSTRAINT fk_trial_consultation FOREIGN KEY (consultation_id) REFERENCES consultation_sessions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE consultation_messages (
  id BIGINT NOT NULL AUTO_INCREMENT,
  consultation_id VARCHAR(36) NOT NULL,
  sender_id BIGINT NOT NULL,
  client_message_id VARCHAR(80) NOT NULL,
  body TEXT NOT NULL,
  sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  delivered_at TIMESTAMP NULL,
  read_at TIMESTAMP NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_message_client_id (consultation_id, sender_id, client_message_id),
  KEY ix_messages_conversation (consultation_id, id),
  CONSTRAINT fk_message_consultation FOREIGN KEY (consultation_id) REFERENCES consultation_sessions(id),
  CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE student_wallets (
  student_id BIGINT NOT NULL,
  balance_paise BIGINT NOT NULL DEFAULT 0,
  total_recharged_paise BIGINT NOT NULL DEFAULT 0,
  total_spent_paise BIGINT NOT NULL DEFAULT 0,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (student_id),
  CONSTRAINT fk_wallet_student FOREIGN KEY (student_id) REFERENCES users(id),
  CONSTRAINT chk_wallet_nonnegative CHECK (balance_paise >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE wallet_transactions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  consultation_id VARCHAR(36) NULL,
  payment_order_id VARCHAR(40) NULL,
  idempotency_key VARCHAR(120) NOT NULL,
  type ENUM('WALLET_RECHARGE','CONSULTATION_DEBIT','REFUND','PROMOTIONAL_CREDIT','ADMIN_ADJUSTMENT') NOT NULL,
  status ENUM('PENDING','COMPLETED','FAILED','REVERSED') NOT NULL,
  amount_paise BIGINT NOT NULL,
  description VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_wallet_idempotency (idempotency_key),
  KEY ix_wallet_history (student_id, created_at),
  CONSTRAINT fk_wallet_tx_student FOREIGN KEY (student_id) REFERENCES users(id),
  CONSTRAINT fk_wallet_tx_consult FOREIGN KEY (consultation_id) REFERENCES consultation_sessions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE razorpay_orders (
  id VARCHAR(36) NOT NULL,
  student_id BIGINT NOT NULL,
  gateway_order_id VARCHAR(64) NOT NULL,
  gateway_payment_id VARCHAR(64) NULL,
  amount_paise BIGINT NOT NULL,
  currency CHAR(3) NOT NULL DEFAULT 'INR',
  status ENUM('CREATED','AUTHORIZED','CAPTURED','FAILED','REFUNDED') NOT NULL DEFAULT 'CREATED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  captured_at TIMESTAMP NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_gateway_order (gateway_order_id),
  UNIQUE KEY uq_gateway_payment (gateway_payment_id),
  KEY ix_razorpay_student (student_id, created_at),
  CONSTRAINT fk_razorpay_student FOREIGN KEY (student_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE razorpay_webhook_events (
  event_id VARCHAR(100) NOT NULL,
  event_type VARCHAR(80) NOT NULL,
  received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE consultation_reviews (
  id BIGINT NOT NULL AUTO_INCREMENT,
  consultation_id VARCHAR(36) NOT NULL,
  student_id BIGINT NOT NULL,
  faculty_id BIGINT NOT NULL,
  rating TINYINT NOT NULL,
  review_text VARCHAR(2000) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_review_consultation (consultation_id),
  KEY ix_reviews_faculty (faculty_id, created_at),
  CONSTRAINT fk_review_consultation FOREIGN KEY (consultation_id) REFERENCES consultation_sessions(id),
  CONSTRAINT fk_review_student FOREIGN KEY (student_id) REFERENCES users(id),
  CONSTRAINT fk_review_faculty FOREIGN KEY (faculty_id) REFERENCES users(id),
  CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE faculty_settlements (
  id BIGINT NOT NULL AUTO_INCREMENT,
  faculty_id BIGINT NOT NULL,
  amount_paise BIGINT NOT NULL,
  status ENUM('REQUESTED','APPROVED','REJECTED','PROCESSING','PAID') NOT NULL DEFAULT 'REQUESTED',
  payment_reference VARCHAR(120) NULL,
  admin_note VARCHAR(1000) NULL,
  requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY ix_settlements_faculty_status (faculty_id, status, requested_at),
  CONSTRAINT fk_settlement_faculty FOREIGN KEY (faculty_id) REFERENCES users(id),
  CONSTRAINT chk_settlement_amount CHECK (amount_paise > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE faculty_earnings (
  id BIGINT NOT NULL AUTO_INCREMENT,
  consultation_id VARCHAR(36) NOT NULL,
  faculty_id BIGINT NOT NULL,
  gross_paise BIGINT NOT NULL,
  commission_paise BIGINT NOT NULL,
  net_paise BIGINT NOT NULL,
  status ENUM('AVAILABLE','REQUESTED','PAID') NOT NULL DEFAULT 'AVAILABLE',
  settlement_id BIGINT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_earning_consultation (consultation_id),
  KEY ix_earnings_faculty_status (faculty_id,status,created_at),
  CONSTRAINT fk_earning_consultation FOREIGN KEY (consultation_id) REFERENCES consultation_sessions(id),
  CONSTRAINT fk_earning_faculty FOREIGN KEY (faculty_id) REFERENCES users(id),
  CONSTRAINT fk_earning_settlement FOREIGN KEY (settlement_id) REFERENCES faculty_settlements(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE faculty_rate_history (
  id BIGINT NOT NULL AUTO_INCREMENT,
  faculty_id BIGINT NOT NULL,
  rate_paise BIGINT NOT NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY ix_rate_history_faculty (faculty_id,changed_at),
  CONSTRAINT fk_rate_history_faculty FOREIGN KEY (faculty_id) REFERENCES users(id),
  CONSTRAINT chk_rate_history_positive CHECK (rate_paise >= 1000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO faculty_rate_history(faculty_id,rate_paise)
SELECT user_id,consultation_rate_paise FROM faculty_profiles WHERE consultation_rate_paise>=1000;

CREATE TABLE admin_audit_logs (
  id BIGINT NOT NULL AUTO_INCREMENT,
  actor_id BIGINT NOT NULL,
  event_type VARCHAR(80) NOT NULL,
  entity_type VARCHAR(80) NOT NULL,
  entity_id VARCHAR(80) NOT NULL,
  details VARCHAR(1000) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY ix_admin_audit_recent (created_at,actor_id),
  CONSTRAINT fk_admin_audit_actor FOREIGN KEY (actor_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

UPDATE cms_content
SET payload=JSON_SET(payload, '$.description', 'Speak with approved college and university faculty. Every consultation starts with a free three-minute introduction.')
WHERE section='site-copy' AND slug='faculty-section';

INSERT IGNORE INTO user_roles(user_id,role_id)
SELECT sp.user_id,r.id FROM student_profiles sp JOIN roles r ON r.code='STUDENT';
INSERT IGNORE INTO user_roles(user_id,role_id)
SELECT fp.user_id,r.id FROM faculty_profiles fp JOIN roles r ON r.code='FACULTY';
