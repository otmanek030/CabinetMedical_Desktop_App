package com.cabinetmedical.dao;

import com.cabinetmedical.model.Patient;
import java.util.List;

/**
 * Interface DAO pour la gestion des Patients
 * Pattern DAO (Data Access Object)
 */
public interface PatientDAO {

    /**
     * Ajouter un nouveau patient
     * 
     * @param patient Le patient à ajouter
     * @return true si l'ajout est réussi, false sinon
     */
    boolean ajouterPatient(Patient patient);

    /**
     * Modifier les informations d'un patient existant
     * 
     * @param patient Le patient avec les nouvelles informations
     * @return true si la modification est réussie, false sinon
     */
    boolean modifierPatient(Patient patient);

    /**
     * Supprimer un patient
     * 
     * @param idPatient L'identifiant du patient à supprimer
     * @return true si la suppression est réussie, false sinon
     */
    boolean supprimerPatient(int idPatient);

    /**
     * Rechercher un patient par son identifiant
     * 
     * @param idPatient L'identifiant du patient
     * @return Le patient trouvé ou null
     */
    Patient rechercherPatientParId(int idPatient);

    /**
     * Rechercher des patients par nom ou prénom
     * 
     * @param critere Le critère de recherche (nom ou prénom)
     * @return Liste des patients trouvés
     */
    List<Patient> rechercherPatients(String critere);

    /**
     * Récupérer tous les patients
     * 
     * @return Liste de tous les patients
     */
    List<Patient> obtenirTousLesPatients();

    /**
     * Vérifier si un numéro de téléphone existe déjà
     * 
     * @param telephone Le numéro de téléphone
     * @return true si le téléphone existe, false sinon
     */
    boolean telephoneExiste(String telephone);
}
