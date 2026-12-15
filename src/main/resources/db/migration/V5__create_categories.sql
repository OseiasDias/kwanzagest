-- ============================================
-- V5: Categorias (predefinidas e personalizadas)
-- ============================================

CREATE TABLE categories (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    type        VARCHAR(20)  NOT NULL,
    icon        VARCHAR(50),
    color       VARCHAR(20),
    is_default  BOOLEAN      NOT NULL DEFAULT FALSE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_categories_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_categories_type
        CHECK (type IN ('INCOME', 'EXPENSE'))
);

-- Índices
CREATE INDEX idx_categories_user_id ON categories(user_id);
CREATE INDEX idx_categories_type    ON categories(type);
CREATE INDEX idx_categories_active  ON categories(active);

-- Unicidade: nome único por utilizador (e tipo)
CREATE UNIQUE INDEX uq_categories_user_name_type
    ON categories(user_id, lower(name), type)
    WHERE user_id IS NOT NULL;

-- Unicidade global para categorias predefinidas (user_id IS NULL)
CREATE UNIQUE INDEX uq_categories_default_name_type
    ON categories(lower(name), type)
    WHERE user_id IS NULL AND is_default = TRUE;

-- Trigger updated_at
CREATE TRIGGER trg_categories_updated_at
    BEFORE UPDATE ON categories
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- Dados iniciais: categorias predefinidas (user_id NULL, is_default TRUE)
-- ============================================

-- Receitas
INSERT INTO categories (user_id, name, description, type, icon, color, is_default, active) VALUES
    (NULL, 'Salário',           'Salário mensal',                   'INCOME',  'briefcase',  '#22C55E', TRUE, TRUE),
    (NULL, 'Negócios',          'Receitas de negócios próprios',    'INCOME',  'store',      '#16A34A', TRUE, TRUE),
    (NULL, 'Freelance',         'Trabalhos independentes',          'INCOME',  'laptop',     '#10B981', TRUE, TRUE),
    (NULL, 'Investimentos',     'Rendimentos de investimentos',     'INCOME',  'trending-up','#0EA5E9', TRUE, TRUE),
    (NULL, 'Outros Rendimentos','Outras fontes de rendimento',      'INCOME',  'plus-circle','#64748B', TRUE, TRUE);

-- Despesas
INSERT INTO categories (user_id, name, description, type, icon, color, is_default, active) VALUES
    (NULL, 'Alimentação',       'Supermercado, refeições',          'EXPENSE', 'utensils',   '#EF4444', TRUE, TRUE),
    (NULL, 'Transporte',        'Combustível, táxis, transportes',  'EXPENSE', 'car',        '#F97316', TRUE, TRUE),
    (NULL, 'Habitação',         'Renda, condomínio, energia',       'EXPENSE', 'home',       '#8B5CF6', TRUE, TRUE),
    (NULL, 'Saúde',             'Consultas, medicamentos',          'EXPENSE', 'heart-pulse','#EC4899', TRUE, TRUE),
    (NULL, 'Educação',          'Propinas, livros, cursos',         'EXPENSE', 'graduation-cap','#3B82F6', TRUE, TRUE),
    (NULL, 'Internet',          'Internet, telefone, TV',           'EXPENSE', 'wifi',       '#06B6D4', TRUE, TRUE),
    (NULL, 'Lazer',             'Entretenimento, restaurantes',     'EXPENSE', 'gamepad-2',  '#A855F7', TRUE, TRUE),
    (NULL, 'Outros',            'Outras despesas',                  'EXPENSE', 'more-horizontal','#6B7280', TRUE, TRUE);