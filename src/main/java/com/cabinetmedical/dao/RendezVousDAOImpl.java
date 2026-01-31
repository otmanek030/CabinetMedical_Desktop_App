package com.cabinetmedical.dao;

import com.cabinetmedical.model.RendezVous;
import com.cabinetmedical.database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation de l'interface RendezVousDAO
 */
public class RendezVousDAOImpl implements RendezVousDAO {

    private Connection connection;

    public RendezVousDAOImpl() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean ajouterRendezVous(RendezVous rendezVous) {
        String sql = "INSERT INTO RendezVous (date, id_patient, id_medecin, statut) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setTimestamp(1, Timestamp.valueOf(rendezVous.getDate()));
            pstmt.setInt(2, rendezVous.getIdPatient());
            pstmt.setInt(3, rendezVous.getIdMedecin());
            pstmt.setString(4, rendezVous.getStatut());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        rendezVous.setIdRdv(generatedKeys.getInt(1));
                    }
                }
                System.out.println("✓ Rendez-vous ajouté avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'ajout du rendez-vous");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean modifierRendezVous(RendezVous rendezVous) {
        String sql = "UPDATE RendezVous SET date = ?, id_patient = ?, id_medecin = ?, statut = ? WHERE id_rdv = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setTimestamp(1, Timestamp.valueOf(rendezVous.getDate()));
            pstmt.setInt(2, rendezVous.getIdPatient());
            pstmt.setInt(3, rendezVous.getIdMedecin());
            pstmt.setString(4, rendezVous.getStatut());
            pstmt.setInt(5, rendezVous.getIdRdv());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Rendez-vous modifié avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la modification du rendez-vous");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean supprimerRendezVous(int idRdv) {
        String sql = "DELETE FROM RendezVous WHERE id_rdv = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idRdv);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Rendez-vous supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la suppression du rendez-vous");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public RendezVous rechercherRendezVousParId(int idRdv) {
        String sql = "SELECT r.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM RendezVous r " +
                "JOIN Patients p ON r.id_patient = p.id_patient " +
                "JOIN Medecins m ON r.id_medecin = m.id_medecin " +
                "WHERE r.id_rdv = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idRdv);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extraireRendezVous(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche du rendez-vous");
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<RendezVous> obtenirRendezVousParPatient(int idPatient) {
        List<RendezVous> rendezVousList = new ArrayList<>();
        String sql = "SELECT r.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM RendezVous r " +
                "JOIN Patients p ON r.id_patient = p.id_patient " +
                "JOIN Medecins m ON r.id_medecin = m.id_medecin " +
                "WHERE r.id_patient = ? ORDER BY r.date DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idPatient);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rendezVousList.add(extraireRendezVous(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des rendez-vous du patient");
            e.printStackTrace();
        }
        return rendezVousList;
    }

    @Override
    public List<RendezVous> obtenirRendezVousParMedecin(int idMedecin) {
        List<RendezVous> rendezVousList = new ArrayList<>();
        String sql = "SELECT r.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM RendezVous r " +
                "JOIN Patients p ON r.id_patient = p.id_patient " +
                "JOIN Medecins m ON r.id_medecin = m.id_medecin " +
                "WHERE r.id_medecin = ? ORDER BY r.date DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idMedecin);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rendezVousList.add(extraireRendezVous(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des rendez-vous du médecin");
            e.printStackTrace();
        }
        return rendezVousList;
    }

    @Override
    public List<RendezVous> obtenirTousLesRendezVous() {
        List<RendezVous> rendezVousList = new ArrayList<>();
        String sql = "SELECT r.*, p.nom as patient_nom, p.prenom as patient_prenom, " +
                "m.nom as medecin_nom, m.specialite " +
                "FROM RendezVous r " +
                "JOIN Patients p ON r.id_patient = p.id_patient " +
                "JOIN Medecins m ON r.id_medecin = m.id_medecin " +
                "ORDER BY r.date DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                rendezVousList.add(extraireRendezVous(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des rendez-vous");
            e.printStackTrace();
        }
        return rendezVousList;
    }

    @Override
    public boolean medecinDisponible(int idMedecin, LocalDateTime date) {
        String sql = "SELECT COUNT(*) FROM RendezVous WHERE id_medecin = ? AND date = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idMedecin);
            pstmt.setTimestamp(2, Timestamp.valueOf(date));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Méthode utilitaire pour extraire un RendezVous depuis un ResultSet
     */
    private RendezVous extraireRendezVous(ResultSet rs) throws SQLException {
        RendezVous rdv = new RendezVous(
                rs.getInt("id_rdv"),
                rs.getTimestamp("date").toLocalDateTime(),
                rs.getInt("id_patient"),
                rs.getInt("id_medecin"),
                rs.getString("statut"));

        // Informations supplémentaires pour l'affichage
        rdv.setNomPatient(rs.getString("patient_nom"));
        rdv.setPrenomPatient(rs.getString("patient_prenom"));
        rdv.setNomMedecin(rs.getString("medecin_nom"));
        rdv.setSpecialiteMedecin(rs.getString("specialite"));

        return rdv;
    }
}
