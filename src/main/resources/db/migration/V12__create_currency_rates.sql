-- ============================================
-- V12: Taxas de câmbio
-- ============================================

CREATE TABLE currency_rates (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    base_currency   VARCHAR(3)   NOT NULL,
    target_currency VARCHAR(3)   NOT NULL,
    exchange_rate   NUMERIC(19, 6) NOT NULL,
    effective_date  DATE         NOT NULL,
    source          VARCHAR(100),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_currency_rates_base_length
        CHECK (char_length(base_currency) = 3),
    CONSTRAINT chk_currency_rates_target_length
        CHECK (char_length(target_currency) = 3),
    CONSTRAINT chk_currency_rates_base_diff_target
        CHECK (base_currency <> target_currency),
    CONSTRAINT chk_currency_rates_exchange_rate_positive
        CHECK (exchange_rate > 0),
    CONSTRAINT uq_currency_rates_pair_date
        UNIQUE (base_currency, target_currency, effective_date)
);

CREATE INDEX idx_currency_rates_pair  ON currency_rates(base_currency, target_currency);
CREATE INDEX idx_currency_rates_date  ON currency_rates(effective_date DESC);