package com.cabinetmedical.dao;

import com.cabinetmedical.model.Medecin;
import com.cabinetmedical.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation de l'interface MedecinDAO
 */
public class MedecinDAOImpl implements MedecinDAO {

    private Connection connection;

    public MedecinDAOImpl() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean ajouterMedecin(Medecin medecin) {
        String sql = "INSERT INTO Medecins (nom, specialite, telephone) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, medecin.getNom());
            pstmt.setString(2, medecin.getSpecialite());
            pstmt.setString(3, medecin.getTelephone());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        medecin.setIdMedecin(generatedKeys.getInt(1));
                    }
                }
                System.out.println("✓ Médecin ajouté avec succès : " + medecin.getNom());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'ajout du médecin");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean modifierMedecin(Medecin medecin) {
        String sql = "UPDATE Medecins SET nom = ?, specialite = ?, telephone = ? WHERE id_medecin = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, medecin.getNom());
            pstmt.setString(2, medecin.getSpecialite());
            pstmt.setString(3, medecin.getTelephone());
            pstmt.setInt(4, medecin.getIdMedecin());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Médecin modifié avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la modification du médecin");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean supprimerMedecin(int idMedecin) {
        String sql = "DELETE FROM Medecins WHERE id_medecin = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idMedecin);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✓ Médecin supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la suppression du médecin");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Medecin rechercherMedecinParId(int idMedecin) {
        String sql = "SELECT * FROM Medecins WHERE id_medecin = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idMedecin);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extraireMedecin(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche du médecin");
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Medecin> listerMedecinsParSpecialite(String specialite) {
        List<Medecin> medecins = new ArrayList<>();
        String sql = "SELECT * FROM Medecins WHERE specialite = ? ORDER BY nom";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, specialite);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    medecins.add(extraireMedecin(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la liste des médecins par spécialité");
            e.printStackTrace();
        }
        return medecins;
    }

    @Override
    public List<Medecin> obtenirTousLesMedecins() {
        List<Medecin> medecins = new ArrayList<>();
        String sql = "SELECT * FROM Medecins ORDER BY nom";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                medecins.add(extraireMedecin(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des médecins");
            e.printStackTrace();
        }
        return medecins;
    }

    @Override
    public List<Medecin> rechercherMedecins(String critere) {
        List<Medecin> medecins = new ArrayList<>();
        String sql = "SELECT * FROM Medecins WHERE nom LIKE ? OR specialite LIKE ? OR telephone LIKE ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + critere + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    medecins.add(extraireMedecin(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche des médecins");
            e.printStackTrace();
        }
        return medecins;
    }

    /**
     * Méthode utilitaire pour extraire un Medecin depuis un ResultSet
     */
    private Medecin extraireMedecin(ResultSet rs) throws SQLException {
        return new Medecin(
                rs.getInt("id_medecin"),
                rs.getString("nom"),
                rs.getString("specialite"),
                rs.getString("telephone"));
    }
}
