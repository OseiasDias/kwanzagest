-- ============================================
-- V7: Transferências entre contas
-- ============================================

CREATE TABLE transfers (
    id                    UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id               UUID NOT NULL,
    source_account_id     UUID NOT NULL,
    destination_account_id UUID NOT NULL,
    amount                NUMERIC(19, 4) NOT NULL,
    description           VARCHAR(255),
    transfer_date         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    status                VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    reference             VARCHAR(100),
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_transfers_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_transfers_source_account
        FOREIGN KEY (source_account_id) REFERENCES financial_accounts(id) ON DELETE RESTRICT,
    CONSTRAINT fk_transfers_destination_account
        FOREIGN KEY (destination_account_id) REFERENCES financial_accounts(id) ON DELETE RESTRICT,
    CONSTRAINT chk_transfers_status
        CHECK (status IN ('COMPLETED', 'PENDING', 'CANCELLED')),
    CONSTRAINT chk_transfers_amount_positive
        CHECK (amount > 0),
    CONSTRAINT chk_transfers_different_accounts
        CHECK (source_account_id <> destination_account_id)
);

CREATE INDEX idx_transfers_user_id              ON transfers(user_id);
CREATE INDEX idx_transfers_source_account_id    ON transfers(source_account_id);
CREATE INDEX idx_transfers_destination_account_id ON transfers(destination_account_id);
CREATE INDEX idx_transfers_status               ON transfers(status);
CREATE INDEX idx_transfers_date                 ON transfers(transfer_date);
CREATE INDEX idx_transfers_user_date            ON transfers(user_id, transfer_date DESC);

CREATE TRIGGER trg_transfers_updated_at
    BEFORE UPDATE ON transfers
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();