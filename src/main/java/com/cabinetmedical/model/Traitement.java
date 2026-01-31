package com.cabinetmedical.model;

import java.time.LocalDateTime;

/**
 * Classe modèle représentant un Traitement
 */
public class Traitement {
    private int idTraitement;
    private String description;
    private double cout;
    private int idPatient;
    private int idMedecin;
    private LocalDateTime dateTraitement;

    // Attributs supplémentaires pour l'affichage
    private String nomPatient;
    private String prenomPatient;
    private String nomMedecin;
    private String specialiteMedecin;

    // Constructeurs
    public Traitement() {
    }

    public Traitement(String description, double cout, int idPatient, int idMedecin) {
        this.description = description;
        this.cout = cout;
        this.idPatient = idPatient;
        this.idMedecin = idMedecin;
        this.dateTraitement = LocalDateTime.now();
    }

    public Traitement(int idTraitement, String description, double cout, int idPatient, int idMedecin,
            LocalDateTime dateTraitement) {
        this.idTraitement = idTraitement;
        this.description = description;
        this.cout = cout;
        this.idPatient = idPatient;
        this.idMedecin = idMedecin;
        this.dateTraitement = dateTraitement;
    }

    // Getters et Setters
    public int getIdTraitement() {
        return idTraitement;
    }

    public void setIdTraitement(int idTraitement) {
        this.idTraitement = idTraitement;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getCout() {
        return cout;
    }

    public void setCout(double cout) {
        this.cout = cout;
    }

    public int getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(int idPatient) {
        this.idPatient = idPatient;
    }

    public int getIdMedecin() {
        return idMedecin;
    }

    public void setIdMedecin(int idMedecin) {
        this.idMedecin = idMedecin;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public String getNomPatient() {
        return nomPatient;
    }

    public void setNomPatient(String nomPatient) {
        this.nomPatient = nomPatient;
    }

    public String getPrenomPatient() {
        return prenomPatient;
    }

    public void setPrenomPatient(String prenomPatient) {
        this.prenomPatient = prenomPatient;
    }

    public String getNomMedecin() {
        return nomMedecin;
    }

    public void setNomMedecin(String nomMedecin) {
        this.nomMedecin = nomMedecin;
    }

    public String getSpecialiteMedecin() {
        return specialiteMedecin;
    }

    public void setSpecialiteMedecin(String specialiteMedecin) {
        this.specialiteMedecin = specialiteMedecin;
    }

    public String getPatientComplet() {
        return prenomPatient != null ? prenomPatient + " " + nomPatient : "";
    }

    public String getMedecinComplet() {
        return nomMedecin != null ? nomMedecin + " (" + specialiteMedecin + ")" : "";
    }

    @Override
    public String toString() {
        return "Traitement{" +
                "idTraitement=" + idTraitement +
                ", description='" + description + '\'' +
                ", cout=" + cout +
                ", idPatient=" + idPatient +
                ", idMedecin=" + idMedecin +
                ", dateTraitement=" + dateTraitement +
                '}';
    }
}
