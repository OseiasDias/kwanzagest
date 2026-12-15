-- ============================================
-- V8: Orçamentos, Categorias associadas e Alertas
-- ============================================

CREATE TABLE budgets (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id          UUID NOT NULL,
    name             VARCHAR(150) NOT NULL,
    amount_limit     NUMERIC(19, 4) NOT NULL,
    period           VARCHAR(20)  NOT NULL,
    start_date       DATE NOT NULL,
    end_date         DATE NOT NULL,
    alert_threshold  NUMERIC(5, 2) NOT NULL DEFAULT 80.00,
    status           VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_budgets_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_budgets_period
        CHECK (period IN ('WEEKLY', 'MONTHLY', 'YEARLY')),
    CONSTRAINT chk_budgets_status
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_budgets_amount_positive
        CHECK (amount_limit > 0),
    CONSTRAINT chk_budgets_dates
        CHECK (end_date >= start_date),
    CONSTRAINT chk_budgets_threshold
        CHECK (alert_threshold > 0 AND alert_threshold <= 200)
);

CREATE INDEX idx_budgets_user_id ON budgets(user_id);
CREATE INDEX idx_budgets_status  ON budgets(status);
CREATE INDEX idx_budgets_period  ON budgets(period);

CREATE TRIGGER trg_budgets_updated_at
    BEFORE UPDATE ON budgets
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Categorias associadas ao orçamento
CREATE TABLE budget_categories (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    budget_id        UUID NOT NULL,
    category_id      UUID NOT NULL,
    allocated_amount NUMERIC(19, 4) NOT NULL,

    CONSTRAINT fk_budget_categories_budget
        FOREIGN KEY (budget_id) REFERENCES budgets(id) ON DELETE CASCADE,
    CONSTRAINT fk_budget_categories_category
        FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    CONSTRAINT chk_budget_categories_allocated_positive
        CHECK (allocated_amount > 0),
    CONSTRAINT uq_budget_categories UNIQUE (budget_id, category_id)
);

CREATE INDEX idx_budget_categories_budget_id   ON budget_categories(budget_id);
CREATE INDEX idx_budget_categories_category_id ON budget_categories(category_id);

-- Alertas gerados pelos orçamentos
CREATE TABLE budget_alerts (
    id                   UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    budget_id            UUID NOT NULL,
    user_id              UUID NOT NULL,
    threshold_percentage NUMERIC(5, 2) NOT NULL,
    current_spent        NUMERIC(19, 4) NOT NULL,
    triggered_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    status               VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    CONSTRAINT fk_budget_alerts_budget
        FOREIGN KEY (budget_id) REFERENCES budgets(id) ON DELETE CASCADE,
    CONSTRAINT fk_budget_alerts_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_budget_alerts_status
        CHECK (status IN ('PENDING', 'SENT', 'READ'))
);

CREATE INDEX idx_budget_alerts_budget_id ON budget_alerts(budget_id);
CREATE INDEX idx_budget_alerts_user_id   ON budget_alerts(user_id);
CREATE INDEX idx_budget_alerts_status    ON budget_alerts(status);