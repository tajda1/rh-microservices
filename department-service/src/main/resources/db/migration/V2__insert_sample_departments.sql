-- Insertion de départements de test pour démonstration

-- Département Ressources Humaines
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('RH', 'Ressources Humaines', 'Gestion du personnel, recrutement et formation', 500000, 'Actif', 'Bâtiment A, 2ème étage', '+212 5 22 00 00 00', 'rh@entreprise.com', NOW(), NOW());

-- Département Informatique
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('IT', 'Informatique', 'Développement, maintenance et support technique', 750000, 'Actif', 'Bâtiment C, 1er étage', '+212 5 22 00 00 01', 'it@entreprise.com', NOW(), NOW());

-- Département Finance
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('FIN', 'Finance', 'Comptabilité, budget et contrôle de gestion', 400000, 'Actif', 'Bâtiment A, 3ème étage', '+212 5 22 00 00 02', 'finance@entreprise.com', NOW(), NOW());

-- Département Marketing
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('MKT', 'Marketing', 'Communication, publicité et relations publiques', 600000, 'Actif', 'Bâtiment B, 1er étage', '+212 5 22 00 00 03', 'marketing@entreprise.com', NOW(), NOW());

-- Département Commercial
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('COM', 'Commercial', 'Ventes, relation client et développement commercial', 800000, 'Actif', 'Bâtiment B, 2ème étage', '+212 5 22 00 00 04', 'commercial@entreprise.com', NOW(), NOW());

-- Département Logistique (Inactif pour test)
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('LOG', 'Logistique', 'Gestion des stocks et approvisionnement', 300000, 'Inactif', 'Entrepôt, Rez-de-chaussée', '+212 5 22 00 00 05', 'logistique@entreprise.com', NOW(), NOW());

-- Département Qualité
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('QUA', 'Qualité', 'Contrôle qualité et amélioration continue', 250000, 'Actif', 'Bâtiment A, 1er étage', '+212 5 22 00 00 06', 'qualite@entreprise.com', NOW(), NOW());

-- Département Recherche & Développement
INSERT INTO departments (code, name, description, budget, status, location, phone, email, created_at, updated_at)
VALUES ('RD', 'Recherche & Développement', 'Innovation et développement de nouveaux produits', 900000, 'Actif', 'Bâtiment C, 3ème étage', '+212 5 22 00 00 07', 'rd@entreprise.com', NOW(), NOW());
