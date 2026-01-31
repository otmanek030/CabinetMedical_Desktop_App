package com.cabinetmedical.dao;

import com.cabinetmedical.model.RendezVous;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface DAO pour la gestion des Rendez-vous
 */
public interface RendezVousDAO {

    /**
     * Enregistrer un nouveau rendez-vous
     */
    boolean ajouterRendezVous(RendezVous rendezVous);

    /**
     * Modifier un rendez-vous existant
     */
    boolean modifierRendezVous(RendezVous rendezVous);

    /**
     * Supprimer un rendez-vous
     */
    boolean supprimerRendezVous(int idRdv);

    /**
     * Rechercher un rendez-vous par son identifiant
     */
    RendezVous rechercherRendezVousParId(int idRdv);

    /**
     * Afficher les rendez-vous d'un patient
     */
    List<RendezVous> obtenirRendezVousParPatient(int idPatient);

    /**
     * Afficher les rendez-vous d'un médecin
     */
    List<RendezVous> obtenirRendezVousParMedecin(int idMedecin);

    /**
     * Obtenir tous les rendez-vous
     */
    List<RendezVous> obtenirTousLesRendezVous();

    /**
     * Vérifier la disponibilité d'un médecin à une date donnée
     */
    boolean medecinDisponible(int idMedecin, LocalDateTime date);
}
