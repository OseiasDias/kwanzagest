-- ============================================
-- V4: Contas financeiras
-- ============================================

CREATE TABLE financial_accounts (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID NOT NULL,
    name            VARCHAR(150) NOT NULL,
    account_type    VARCHAR(30)  NOT NULL,
    institution     VARCHAR(150),
    initial_balance NUMERIC(19, 4) NOT NULL DEFAULT 0,
    current_balance NUMERIC(19, 4) NOT NULL DEFAULT 0,
    currency        VARCHAR(3)   NOT NULL DEFAULT 'AOA',
    description     TEXT,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_financial_accounts_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_financial_accounts_type
        CHECK (account_type IN ('BANK', 'CASH', 'DIGITAL_WALLET', 'SAVINGS')),
    CONSTRAINT chk_financial_accounts_currency_length
        CHECK (char_length(currency) = 3)
);

CREATE INDEX idx_financial_accounts_user_id ON financial_accounts(user_id);
CREATE INDEX idx_financial_accounts_active  ON financial_accounts(active);
CREATE INDEX idx_financial_accounts_type    ON financial_accounts(account_type);

CREATE TRIGGER trg_financial_accounts_updated_at
    BEFORE UPDATE ON financial_accounts
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();