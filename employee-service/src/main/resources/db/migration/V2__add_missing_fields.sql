-- Ajouter les champs manquants dans la table employees

-- Matricule (identifiant unique de l'employé)
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS matricule VARCHAR(20) UNIQUE;

-- Statut (Actif, Inactif, Congé)
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'Actif';

-- Date de naissance
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS birth_date DATE;

-- Adresse
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS address VARCHAR(255);

-- Générer des matricules pour les employés existants
UPDATE employees 
SET matricule = CONCAT('EMP', LPAD(CAST(id AS CHAR), 3, '0'))
WHERE matricule IS NULL;

-- Mettre à jour le statut par défaut pour les employés existants
UPDATE employees 
SET status = 'Actif'
WHERE status IS NULL;

-- Créer un index sur le matricule pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_employees_matricule ON employees(matricule);

-- Créer un index sur le statut pour les filtres
CREATE INDEX IF NOT EXISTS idx_employees_status ON employees(status);
