CREATE TABLE refresh_tokens (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    receiver_id CHAR(36) REFERENCES users(id),
    token TEXT,
    expiryDate TIMESTAMP DEFAULT NOW(),
    created_at TIMESTAMP DEFAULT NOW()
);