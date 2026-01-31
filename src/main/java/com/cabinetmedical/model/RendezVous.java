package com.cabinetmedical.model;

import java.time.LocalDateTime;

/**
 * Classe modèle représentant un Rendez-vous
 */
public class RendezVous {
    private int idRdv;
    private LocalDateTime date;
    private int idPatient;
    private int idMedecin;
    private String statut;

    // Attributs supplémentaires pour l'affichage
    private String nomPatient;
    private String prenomPatient;
    private String nomMedecin;
    private String specialiteMedecin;

    // Constructeurs
    public RendezVous() {
    }

    public RendezVous(LocalDateTime date, int idPatient, int idMedecin, String statut) {
        this.date = date;
        this.idPatient = idPatient;
        this.idMedecin = idMedecin;
        this.statut = statut;
    }

    public RendezVous(int idRdv, LocalDateTime date, int idPatient, int idMedecin, String statut) {
        this.idRdv = idRdv;
        this.date = date;
        this.idPatient = idPatient;
        this.idMedecin = idMedecin;
        this.statut = statut;
    }

    // Getters et Setters
    public int getIdRdv() {
        return idRdv;
    }

    public void setIdRdv(int idRdv) {
        this.idRdv = idRdv;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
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
        return "RendezVous{" +
                "idRdv=" + idRdv +
                ", date=" + date +
                ", idPatient=" + idPatient +
                ", idMedecin=" + idMedecin +
                ", statut='" + statut + '\'' +
                '}';
    }
}
