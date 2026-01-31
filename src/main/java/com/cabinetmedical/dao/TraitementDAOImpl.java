package com.cabinetmedical.dao;

import com.cabinetmedical.model.Traitement;
import com.cabinetmedical.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation de l'interface TraitementDAO
 */
public class TraitementDAOImpl implements TraitementDAO {

    private Connection connection;

    public TraitementDAOImpl() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean ajouterTraitement(Traitement traitement) {
        String sql = "INSERT INTO Traitements (description, cout, id_patient, id_medecin, date_traitement) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, traitement.getDescription());
            pstmt.setDouble(2, traitement.getCout());
            pstmt.setInt(3, traitement.getIdPatient());
            pstmt.setInt(4, traitement.getIdMedecin());
            pstmt.setTimestamp(5, Timestamp.valueOf(traitement.getDateTraitement()));

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        traitement.setIdTraitement(generatedKeys.getInt(1));
                    }
                }
                System.out.println("✓ Traitement ajouté avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'ajout du traitement");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean modifierTraitement(Traitement traitement) {
        String sql = "UPDATE Traitements SET description = ?, cout = ?, id_patient = ?, id_medecin = ? WHERE id_traitement = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, traitement.getDescription());
            pstmt.setDouble(2, traitement.getCout());
            pstmt.setInt(3, traitement.getIdPatient());
            pstmt.setInt(4, traitement.getIdMedecin());
            pstmt.setInt(5, traitement.getIdTraitement());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Traitement modifié avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la modification du traitement");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean supprimerTraitement(int idTraitement) {
        String sql = "DELETE FROM Traitements WHERE id_traitement = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idTraitement);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Traitement supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la suppression du traitement");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Traitement rechercherTraitementParId(int idTraitement) {
        String sql = "SELECT t.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM Traitements t " +
                "JOIN Patients p ON t.id_patient = p.id_patient " +
                "JOIN Medecins m ON t.id_medecin = m.id_medecin " +
                "WHERE t.id_traitement = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idTraitement);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extraireTraitement(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche du traitement");
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Traitement> obtenirTraitementsParPatient(int idPatient) {
        List<Traitement> traitements = new ArrayList<>();
        String sql = "SELECT t.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM Traitements t " +
                "JOIN Patients p ON t.id_patient = p.id_patient " +
                "JOIN Medecins m ON t.id_medecin = m.id_medecin " +
                "WHERE t.id_patient = ? ORDER BY t.date_traitement DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idPatient);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    traitements.add(extraireTraitement(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des traitements du patient");
            e.printStackTrace();
        }
        return traitements;
    }

    @Override
    public List<Traitement> obtenirTraitementsParMedecin(int idMedecin) {
        List<Traitement> traitements = new ArrayList<>();
        String sql = "SELECT t.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM Traitements t " +
                "JOIN Patients p ON t.id_patient = p.id_patient " +
                "JOIN Medecins m ON t.id_medecin = m.id_medecin " +
                "WHERE t.id_medecin = ? ORDER BY t.date_traitement DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idMedecin);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    traitements.add(extraireTraitement(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des traitements du médecin");
            e.printStackTrace();
        }
        return traitements;
    }

    @Override
    public List<Traitement> obtenirTousLesTraitements() {
        List<Traitement> traitements = new ArrayList<>();
        String sql = "SELECT t.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM Traitements t " +
                "JOIN Patients p ON t.id_patient = p.id_patient " +
                "JOIN Medecins m ON t.id_medecin = m.id_medecin " +
                "ORDER BY t.date_traitement DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                traitements.add(extraireTraitement(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des traitements");
            e.printStackTrace();
        }
        return traitements;
    }

    @Override
    public double calculerCoutTotalPatient(int idPatient) {
        String sql = "SELECT SUM(cout) as total FROM Traitements WHERE id_patient = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idPatient);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors du calcul du coût total");
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Méthode utilitaire pour extraire un Traitement depuis un ResultSet
     */
    private Traitement extraireTraitement(ResultSet rs) throws SQLException {
        Traitement traitement = new Traitement(
                rs.getInt("id_traitement"),
                rs.getString("description"),
                rs.getDouble("cout"),
                rs.getInt("id_patient"),
                rs.getInt("id_medecin"),
                rs.getTimestamp("date_traitement").toLocalDateTime());

        // Informations supplémentaires pour l'affichage
        traitement.setNomPatient(rs.getString("patient_nom"));
        traitement.setPrenomPatient(rs.getString("patient_prenom"));
        traitement.setNomMedecin(rs.getString("medecin_nom"));
        traitement.setSpecialiteMedecin(rs.getString("specialite"));

        return traitement;
    }
}
