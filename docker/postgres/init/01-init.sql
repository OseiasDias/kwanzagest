-- ============================================
-- KwanzaGest - Inicialização do PostgreSQL
-- ============================================
-- Este script é executado apenas na primeira criação do volume.
-- As tabelas são criadas pelas migrações Flyway (V1–V12) no arranque da app.

-- Extensões úteis
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Timezone
SET TIME ZONE 'UTC';

-- Comentário informativo
COMMENT ON DATABASE kwanzagest IS 'Base de dados do KwanzaGest - Sistema de Gestão Financeira Pessoal';