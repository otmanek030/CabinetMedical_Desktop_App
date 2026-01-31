package com.cabinetmedical.dao;

import com.cabinetmedical.model.Patient;
import com.cabinetmedical.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation de l'interface PatientDAO
 * Gère toutes les opérations CRUD pour les patients
 */
public class PatientDAOImpl implements PatientDAO {

    private Connection connection;

    public PatientDAOImpl() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean ajouterPatient(Patient patient) {
        String sql = "INSERT INTO Patients (nom, prenom, date_naissance, adresse, telephone) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, patient.getNom());
            pstmt.setString(2, patient.getPrenom());
            pstmt.setDate(3, Date.valueOf(patient.getDateNaissance()));
            pstmt.setString(4, patient.getAdresse());
            pstmt.setString(5, patient.getTelephone());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Récupérer l'ID généré
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        patient.setIdPatient(generatedKeys.getInt(1));
                    }
                }
                System.out.println("✓ Patient ajouté avec succès : " + patient.getNomComplet());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'ajout du patient");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean modifierPatient(Patient patient) {
        String sql = "UPDATE Patients SET nom = ?, prenom = ?, date_naissance = ?, adresse = ?, telephone = ? WHERE id_patient = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, patient.getNom());
            pstmt.setString(2, patient.getPrenom());
            pstmt.setDate(3, Date.valueOf(patient.getDateNaissance()));
            pstmt.setString(4, patient.getAdresse());
            pstmt.setString(5, patient.getTelephone());
            pstmt.setInt(6, patient.getIdPatient());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Patient modifié avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la modification du patient");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean supprimerPatient(int idPatient) {
        String sql = "DELETE FROM Patients WHERE id_patient = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idPatient);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Patient supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la suppression du patient");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Patient rechercherPatientParId(int idPatient) {
        String sql = "SELECT * FROM Patients WHERE id_patient = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idPatient);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extrairePatient(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche du patient");
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Patient> rechercherPatients(String critere) {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM Patients WHERE nom LIKE ? OR prenom LIKE ? OR telephone LIKE ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + critere + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    patients.add(extrairePatient(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche des patients");
            e.printStackTrace();
        }
        return patients;
    }

    @Override
    public List<Patient> obtenirTousLesPatients() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM Patients ORDER BY nom, prenom";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                patients.add(extrairePatient(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des patients");
            e.printStackTrace();
        }
        return patients;
    }

    @Override
    public boolean telephoneExiste(String telephone) {
        String sql = "SELECT COUNT(*) FROM Patients WHERE telephone = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, telephone);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Méthode utilitaire pour extraire un Patient depuis un ResultSet
     */
    private Patient extrairePatient(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getInt("id_patient"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getDate("date_naissance").toLocalDate(),
                rs.getString("adresse"),
                rs.getString("telephone"));
    }
}
