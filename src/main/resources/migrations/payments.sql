CREATE TABLE payments (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    receiver_id CHAR(36) REFERENCES users(id),
    payer_email VARCHAR(255) NOT NULL,
    payer_name VARCHAR(255) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description TEXT NOT NULL,
    payment_method VARCHAR(20) NOT NULL, -- 'pix' ou 'card'
    status VARCHAR(20) DEFAULT 'pending', -- 'pending', 'approved', 'cancelled'
    mercado_pago_payment_id VARCHAR(255),
    installments INTEGER DEFAULT 1,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);