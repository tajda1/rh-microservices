-- ============================================
-- Table pour stocker les mots de passe en clair
-- ATTENTION: Ceci est une MAUVAISE PRATIQUE de sécurité
-- À utiliser UNIQUEMENT en développement/démonstration
-- ============================================

-- Créer la table sans contrainte de clé étrangère d'abord
CREATE TABLE IF NOT EXISTS plain_passwords (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_plain_passwords_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
