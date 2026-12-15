-- ============================================
-- V9: Metas financeiras e contribuições
-- ============================================

CREATE TABLE savings_goals (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id        UUID NOT NULL,
    name           VARCHAR(150) NOT NULL,
    description    TEXT,
    target_amount  NUMERIC(19, 4) NOT NULL,
    current_amount NUMERIC(19, 4) NOT NULL DEFAULT 0,
    currency       VARCHAR(3)  NOT NULL DEFAULT 'AOA',
    start_date     DATE NOT NULL,
    target_date    DATE,
    status         VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_savings_goals_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_savings_goals_status
        CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_savings_goals_target_positive
        CHECK (target_amount > 0),
    CONSTRAINT chk_savings_goals_current_non_negative
        CHECK (current_amount >= 0),
    CONSTRAINT chk_savings_goals_currency_length
        CHECK (char_length(currency) = 3)
);

CREATE INDEX idx_savings_goals_user_id ON savings_goals(user_id);
CREATE INDEX idx_savings_goals_status  ON savings_goals(status);

CREATE TRIGGER trg_savings_goals_updated_at
    BEFORE UPDATE ON savings_goals
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TABLE goal_contributions (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    goal_id           UUID NOT NULL,
    account_id        UUID NOT NULL,
    amount            NUMERIC(19, 4) NOT NULL,
    contribution_date DATE NOT NULL,
    description       VARCHAR(255),
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_goal_contributions_goal
        FOREIGN KEY (goal_id) REFERENCES savings_goals(id) ON DELETE CASCADE,
    CONSTRAINT fk_goal_contributions_account
        FOREIGN KEY (account_id) REFERENCES financial_accounts(id) ON DELETE RESTRICT,
    CONSTRAINT chk_goal_contributions_amount_positive
        CHECK (amount > 0)
);

CREATE INDEX idx_goal_contributions_goal_id    ON goal_contributions(goal_id);
CREATE INDEX idx_goal_contributions_account_id ON goal_contributions(account_id);
CREATE INDEX idx_goal_contributions_date       ON goal_contributions(contribution_date);