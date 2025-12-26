-- Mise à jour complète de la table employees pour correspondre au frontend

-- Ajouter la colonne matricule si elle n'existe pas
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS matricule VARCHAR(20);

-- Ajouter la colonne statut (renommer status si elle existe)
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS statut VARCHAR(20) DEFAULT 'Actif';

-- Copier les données de status vers statut si la colonne status existe
UPDATE employees 
SET statut = COALESCE(status, 'Actif')
WHERE statut IS NULL OR statut = '';

-- Ajouter la colonne date_naissance
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS date_naissance DATE;

-- Copier les données de birth_date vers date_naissance si elle existe
UPDATE employees 
SET date_naissance = birth_date
WHERE date_naissance IS NULL AND birth_date IS NOT NULL;

-- Ajouter les colonnes de timestamps
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS created_at DATE;

ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS updated_at DATE;

-- Initialiser les timestamps pour les enregistrements existants
UPDATE employees 
SET created_at = COALESCE(created_at, CURRENT_DATE),
    updated_at = COALESCE(updated_at, CURRENT_DATE)
WHERE created_at IS NULL OR updated_at IS NULL;

-- Générer des matricules pour les employés existants qui n'en ont pas
UPDATE employees 
SET matricule = CONCAT('EMP', LPAD(CAST(id AS CHAR), 3, '0'))
WHERE matricule IS NULL OR matricule = '';

-- S'assurer que tous les employés ont un statut
UPDATE employees 
SET statut = 'Actif'
WHERE statut IS NULL OR statut = '';

-- Créer des index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_employees_matricule ON employees(matricule);
CREATE INDEX IF NOT EXISTS idx_employees_statut ON employees(statut);
CREATE INDEX IF NOT EXISTS idx_employees_email ON employees(email);
CREATE INDEX IF NOT EXISTS idx_employees_department ON employees(department_id);

-- Ajouter des contraintes d'unicité
ALTER TABLE employees 
ADD CONSTRAINT IF NOT EXISTS uk_employees_matricule UNIQUE (matricule);

ALTER TABLE employees 
ADD CONSTRAINT IF NOT EXISTS uk_employees_email UNIQUE (email);

-- Supprimer les anciennes colonnes si elles existent (optionnel)
-- ALTER TABLE employees DROP COLUMN IF EXISTS status;
-- ALTER TABLE employees DROP COLUMN IF EXISTS birth_date;
-- ALTER TABLE employees DROP COLUMN IF EXISTS address;
