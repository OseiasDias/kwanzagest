-- ============================================
-- V3: Configurações do utilizador e preferências de notificação
-- ============================================

CREATE TABLE user_settings (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id           UUID NOT NULL UNIQUE,
    default_currency  VARCHAR(3)  NOT NULL DEFAULT 'AOA',
    language          VARCHAR(10) NOT NULL DEFAULT 'pt',
    date_format       VARCHAR(20) NOT NULL DEFAULT 'dd/MM/yyyy',
    theme             VARCHAR(20) NOT NULL DEFAULT 'SYSTEM',
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_user_settings_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_user_settings_theme
        CHECK (theme IN ('LIGHT', 'DARK', 'SYSTEM'))
);

CREATE INDEX idx_user_settings_user_id ON user_settings(user_id);

CREATE TABLE notification_preferences (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id             UUID NOT NULL UNIQUE,
    budget_alerts       BOOLEAN NOT NULL DEFAULT TRUE,
    transaction_alerts  BOOLEAN NOT NULL DEFAULT TRUE,
    goal_alerts         BOOLEAN NOT NULL DEFAULT TRUE,
    email_enabled       BOOLEAN NOT NULL DEFAULT FALSE,
    push_enabled        BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_notification_preferences_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_notification_preferences_user_id ON notification_preferences(user_id);

CREATE TRIGGER trg_user_settings_updated_at
    BEFORE UPDATE ON user_settings
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_notification_preferences_updated_at
    BEFORE UPDATE ON notification_preferences
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();