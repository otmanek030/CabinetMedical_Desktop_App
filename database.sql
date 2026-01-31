-- =========================================
-- Script de création de la base de données
-- Cabinet Médical
-- =========================================

-- Créer la base de données
CREATE DATABASE IF NOT EXISTS CabinetMedical;
USE CabinetMedical;

-- Table Patients
CREATE TABLE IF NOT EXISTS Patients (
    id_patient INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    date_naissance DATE NOT NULL,
    adresse VARCHAR(255),
    telephone VARCHAR(20) NOT NULL,
    UNIQUE KEY unique_telephone (telephone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table Medecins
CREATE TABLE IF NOT EXISTS Medecins (
    id_medecin INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    specialite VARCHAR(100) NOT NULL,
    telephone VARCHAR(20) NOT NULL,
    UNIQUE KEY unique_telephone (telephone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table RendezVous
CREATE TABLE IF NOT EXISTS RendezVous (
    id_rdv INT AUTO_INCREMENT PRIMARY KEY,
    date DATETIME NOT NULL,
    id_patient INT NOT NULL,
    id_medecin INT NOT NULL,
    statut VARCHAR(50) DEFAULT 'Planifié',
    FOREIGN KEY (id_patient) REFERENCES Patients(id_patient) ON DELETE CASCADE,
    FOREIGN KEY (id_medecin) REFERENCES Medecins(id_medecin) ON DELETE CASCADE,
    INDEX idx_patient (id_patient),
    INDEX idx_medecin (id_medecin),
    INDEX idx_date (date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table Traitements
CREATE TABLE IF NOT EXISTS Traitements (
    id_traitement INT AUTO_INCREMENT PRIMARY KEY,
    description TEXT NOT NULL,
    cout DECIMAL(10,2) NOT NULL,
    id_patient INT NOT NULL,
    id_medecin INT NOT NULL,
    date_traitement DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_patient) REFERENCES Patients(id_patient) ON DELETE CASCADE,
    FOREIGN KEY (id_medecin) REFERENCES Medecins(id_medecin) ON DELETE CASCADE,
    INDEX idx_patient (id_patient),
    INDEX idx_medecin (id_medecin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================
-- Données de test
-- =========================================

-- Insertion de patients test
INSERT INTO Patients (nom, prenom, date_naissance, adresse, telephone) VALUES
('Alami', 'Mohammed', '1985-03-15', '12 Rue Hassan II, Casablanca', '0612345678'),
('Bennani', 'Fatima', '1990-07-22', '45 Avenue Mohamed V, Rabat', '0623456789'),
('Chakir', 'Ahmed', '1978-11-30', '78 Boulevard Zerktouni, Marrakech', '0634567890'),
('Douiri', 'Sanaa', '1995-05-18', '23 Rue de Fès, Tanger', '0645678901'),
('El Amrani', 'Youssef', '1982-09-10', '56 Avenue Hassan, Agadir', '0656789012');

-- Insertion de médecins test
INSERT INTO Medecins (nom, specialite, telephone) VALUES
('Dr. Tazi', 'Cardiologie', '0661234567'),
('Dr. Hassani', 'Pédiatrie', '0672345678'),
('Dr. Idrissi', 'Dermatologie', '0683456789'),
('Dr. Kabbaj', 'Ophtalmologie', '0694567890'),
('Dr. Lahlou', 'Médecine Générale', '0665678901');

-- Insertion de rendez-vous test
INSERT INTO RendezVous (date, id_patient, id_medecin, statut) VALUES
('2025-12-28 09:00:00', 1, 1, 'Planifié'),
('2025-12-28 10:30:00', 2, 2, 'Planifié'),
('2025-12-29 14:00:00', 3, 3, 'Planifié'),
('2025-12-30 11:00:00', 4, 4, 'Planifié'),
('2025-12-31 15:30:00', 5, 5, 'Planifié');

-- Insertion de traitements test
INSERT INTO Traitements (description, cout, id_patient, id_medecin) VALUES
('Consultation cardiologique + ECG', 500.00, 1, 1),
('Vaccination enfant + consultation', 300.00, 2, 2),
('Traitement dermatologique acné', 450.00, 3, 3),
('Examen ophtalmologique complet', 400.00, 4, 4),
('Consultation générale + analyses', 250.00, 5, 5);

-- =========================================
-- Vérification
-- =========================================
SELECT 'Base de données créée avec succès !' AS Message;
SELECT COUNT(*) AS NombrePatients FROM Patients;
SELECT COUNT(*) AS NombreMedecins FROM Medecins;
SELECT COUNT(*) AS NombreRendezVous FROM RendezVous;
SELECT COUNT(*) AS NombreTraitements FROM Traitements;
