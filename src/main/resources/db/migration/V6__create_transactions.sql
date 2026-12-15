-- ============================================
-- V6: Transações (receitas e despesas) + anexos
-- ============================================

CREATE TABLE transactions (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id          UUID NOT NULL,
    account_id       UUID NOT NULL,
    category_id      UUID NOT NULL,
    type             VARCHAR(20)  NOT NULL,
    amount           NUMERIC(19, 4) NOT NULL,
    description      VARCHAR(255),
    transaction_date DATE NOT NULL,
    payment_method   VARCHAR(20)  NOT NULL DEFAULT 'CASH',
    status           VARCHAR(20)  NOT NULL DEFAULT 'COMPLETED',
    reference        VARCHAR(100),
    notes            TEXT,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_transactions_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES financial_accounts(id) ON DELETE RESTRICT,
    CONSTRAINT fk_transactions_category
        FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    CONSTRAINT chk_transactions_type
        CHECK (type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_transactions_status
        CHECK (status IN ('COMPLETED', 'PENDING', 'CANCELLED')),
    CONSTRAINT chk_transactions_payment_method
        CHECK (payment_method IN ('CASH', 'CARD', 'TRANSFER', 'OTHER')),
    CONSTRAINT chk_transactions_amount_positive
        CHECK (amount > 0)
);

CREATE INDEX idx_transactions_user_id         ON transactions(user_id);
CREATE INDEX idx_transactions_account_id      ON transactions(account_id);
CREATE INDEX idx_transactions_category_id     ON transactions(category_id);
CREATE INDEX idx_transactions_type            ON transactions(type);
CREATE INDEX idx_transactions_status          ON transactions(status);
CREATE INDEX idx_transactions_date            ON transactions(transaction_date);
CREATE INDEX idx_transactions_user_date       ON transactions(user_id, transaction_date DESC);

CREATE TRIGGER trg_transactions_updated_at
    BEFORE UPDATE ON transactions
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Tabela de anexos (comprovativos)
CREATE TABLE transaction_attachments (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    transaction_id UUID NOT NULL,
    file_name      VARCHAR(255) NOT NULL,
    file_url       VARCHAR(500) NOT NULL,
    file_type      VARCHAR(100),
    file_size      BIGINT,
    uploaded_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_transaction_attachments_transaction
        FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE
);

CREATE INDEX idx_transaction_attachments_transaction_id
    ON transaction_attachments(transaction_id);