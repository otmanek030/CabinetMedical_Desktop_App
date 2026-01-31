package com.cabinetmedical.dao;

import com.cabinetmedical.model.Traitement;
import java.util.List;

/**
 * Interface DAO pour la gestion des Traitements
 */
public interface TraitementDAO {

    /**
     * Ajouter un nouveau traitement
     */
    boolean ajouterTraitement(Traitement traitement);

    /**
     * Modifier un traitement existant
     */
    boolean modifierTraitement(Traitement traitement);

    /**
     * Supprimer un traitement
     */
    boolean supprimerTraitement(int idTraitement);

    /**
     * Rechercher un traitement par son identifiant
     */
    Traitement rechercherTraitementParId(int idTraitement);

    /**
     * Obtenir les traitements d'un patient
     */
    List<Traitement> obtenirTraitementsParPatient(int idPatient);

    /**
     * Obtenir les traitements d'un médecin
     */
    List<Traitement> obtenirTraitementsParMedecin(int idMedecin);

    /**
     * Obtenir tous les traitements
     */
    List<Traitement> obtenirTousLesTraitements();

    /**
     * Calculer le coût total des traitements d'un patient
     */
    double calculerCoutTotalPatient(int idPatient);
}
