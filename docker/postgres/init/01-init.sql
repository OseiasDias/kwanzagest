-- ============================================
-- KwanzaGest - Inicialização do PostgreSQL
-- ============================================

-- Extensões úteis
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Timezone
SET TIME ZONE 'UTC';

-- Comentário informativo
COMMENT ON DATABASE kwanzagest IS 'Base de dados do KwanzaGest - Sistema de Gestão Financeira Pessoal';