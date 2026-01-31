package com.cabinetmedical.dao;

import com.cabinetmedical.model.Medecin;
import java.util.List;

/**
 * Interface DAO pour la gestion des Médecins
 */
public interface MedecinDAO {

    /**
     * Ajouter un nouveau médecin
     */
    boolean ajouterMedecin(Medecin medecin);

    /**
     * Modifier les informations d'un médecin
     */
    boolean modifierMedecin(Medecin medecin);

    /**
     * Supprimer un médecin
     */
    boolean supprimerMedecin(int idMedecin);

    /**
     * Rechercher un médecin par son identifiant
     */
    Medecin rechercherMedecinParId(int idMedecin);

    /**
     * Lister les médecins par spécialité
     */
    List<Medecin> listerMedecinsParSpecialite(String specialite);

    /**
     * Obtenir tous les médecins
     */
    List<Medecin> obtenirTousLesMedecins();

    /**
     * Rechercher des médecins par nom ou spécialité
     */
    List<Medecin> rechercherMedecins(String critere);
}
