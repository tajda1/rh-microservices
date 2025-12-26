-- Script de création de la base de données payroll_db

CREATE DATABASE IF NOT EXISTS payroll_db;
USE payroll_db;

-- Table fiche_paie
CREATE TABLE IF NOT EXISTS fiche_paie (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employe_id BIGINT NOT NULL,
    mois INT NOT NULL,
    annee INT NOT NULL,
    salaire_base DECIMAL(10, 2) NOT NULL,
    primes DECIMAL(10, 2) DEFAULT 0.00,
    deductions DECIMAL(10, 2) DEFAULT 0.00,
    salaire_brut DECIMAL(10, 2) NOT NULL,
    salaire_net DECIMAL(10, 2) NOT NULL,
    date_paiement DATE NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    cotisation_cnss DECIMAL(10, 2) DEFAULT 0.00,
    cotisation_amo DECIMAL(10, 2) DEFAULT 0.00,
    impot_revenu DECIMAL(10, 2) DEFAULT 0.00,
    jours_absence INT DEFAULT 0,
    jours_conge_non_paye INT DEFAULT 0,
    UNIQUE KEY uk_employe_mois_annee (employe_id, mois, annee),
    INDEX idx_employe_id (employe_id),
    INDEX idx_mois_annee (mois, annee),
    INDEX idx_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table element_paie
CREATE TABLE IF NOT EXISTS element_paie (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fiche_paie_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    libelle VARCHAR(255) NOT NULL,
    montant DECIMAL(10, 2) NOT NULL,
    description VARCHAR(500),
    FOREIGN KEY (fiche_paie_id) REFERENCES fiche_paie(id) ON DELETE CASCADE,
    INDEX idx_fiche_paie_id (fiche_paie_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
