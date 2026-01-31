package com.cabinetmedical.ui;

import com.cabinetmedical.dao.PatientDAO;
import com.cabinetmedical.dao.PatientDAOImpl;
import com.cabinetmedical.model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Interface de gestion des patients
 */
public class PatientView {

    private PatientDAO patientDAO;
    private TableView<Patient> tableView;
    private ObservableList<Patient> patientsList;

    private TextField txtNom, txtPrenom, txtAdresse, txtTelephone, txtRecherche;
    private DatePicker dateNaissance;
    private Patient patientSelectionne;

    public PatientView() {
        this.patientDAO = new PatientDAOImpl();
        this.patientsList = FXCollections.observableArrayList();
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Gestion des Patients");

        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(10));

        // Haut : Titre et recherche
        VBox topBox = createTopSection();
        mainLayout.setTop(topBox);

        // Centre : Tableau
        tableView = createTableView();
        mainLayout.setCenter(tableView);

        // Droite : Formulaire
        VBox formBox = createFormSection();
        mainLayout.setRight(formBox);

        // Bas : Boutons d'action
        HBox bottomBox = createBottomSection(stage);
        mainLayout.setBottom(bottomBox);

        // Charger les données
        chargerPatients();

        Scene scene = new Scene(mainLayout, 1100, 700);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createTopSection() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        Label title = new Label("👥 Gestion des Patients");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblRecherche = new Label("Rechercher:");
        txtRecherche = new TextField();
        txtRecherche.setPromptText("Nom, prénom ou téléphone...");
        txtRecherche.setPrefWidth(300);

        Button btnRechercher = new Button("🔍 Rechercher");
        btnRechercher.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        btnRechercher.setOnAction(e -> rechercherPatients());

        Button btnTous = new Button("Tous");
        btnTous.setOnAction(e -> chargerPatients());

        searchBox.getChildren().addAll(lblRecherche, txtRecherche, btnRechercher, btnTous);

        vbox.getChildren().addAll(title, searchBox);
        return vbox;
    }

    private TableView<Patient> createTableView() {
        TableView<Patient> table = new TableView<>();
        table.setItems(patientsList);

        TableColumn<Patient, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idPatient"));
        colId.setPrefWidth(50);

        TableColumn<Patient, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(120);

        TableColumn<Patient, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colPrenom.setPrefWidth(120);

        TableColumn<Patient, LocalDate> colDateNaissance = new TableColumn<>("Date de Naissance");
        colDateNaissance.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));
        colDateNaissance.setPrefWidth(150);

        TableColumn<Patient, String> colAdresse = new TableColumn<>("Adresse");
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colAdresse.setPrefWidth(200);

        TableColumn<Patient, String> colTelephone = new TableColumn<>("Téléphone");
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colTelephone.setPrefWidth(120);

        table.getColumns().addAll(colId, colNom, colPrenom, colDateNaissance, colAdresse, colTelephone);

        // Sélection d'un patient
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherPatient(newVal);
            }
        });

        return table;
    }

    private VBox createFormSection() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setPrefWidth(320);
        vbox.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 10;");

        Label formTitle = new Label("Informations Patient");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Champs du formulaire
        txtNom = new TextField();
        txtNom.setPromptText("Nom");

        txtPrenom = new TextField();
        txtPrenom.setPromptText("Prénom");

        dateNaissance = new DatePicker();
        dateNaissance.setPromptText("Date de naissance");
        dateNaissance.setPrefWidth(280);

        txtAdresse = new TextField();
        txtAdresse.setPromptText("Adresse");

        txtTelephone = new TextField();
        txtTelephone.setPromptText("Téléphone");

        // Boutons d'action du formulaire
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnAjouter = new Button("➕ Ajouter");
        btnAjouter.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnAjouter.setOnAction(e -> ajouterPatient());

        Button btnModifier = new Button("✏️ Modifier");
        btnModifier.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        btnModifier.setOnAction(e -> modifierPatient());

        Button btnEffacer = new Button("🗑️ Effacer");
        btnEffacer.setOnAction(e -> effacerChamps());

        buttonBox.getChildren().addAll(btnAjouter, btnModifier, btnEffacer);

        vbox.getChildren().addAll(
                formTitle,
                new Label("Nom:"), txtNom,
                new Label("Prénom:"), txtPrenom,
                new Label("Date de Naissance:"), dateNaissance,
                new Label("Adresse:"), txtAdresse,
                new Label("Téléphone:"), txtTelephone,
                buttonBox);

        return vbox;
    }

    private HBox createBottomSection(Stage stage) {
        HBox hbox = new HBox(15);
        hbox.setPadding(new Insets(15));
        hbox.setAlignment(Pos.CENTER);

        Button btnSupprimer = new Button("❌ Supprimer le patient sélectionné");
        btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnSupprimer.setOnAction(e -> supprimerPatient());

        Button btnFermer = new Button("🔙 Fermer");
        btnFermer.setOnAction(e -> stage.close());

        hbox.getChildren().addAll(btnSupprimer, btnFermer);
        return hbox;
    }

    private void chargerPatients() {
        patientsList.clear();
        patientsList.addAll(patientDAO.obtenirTousLesPatients());
    }

    private void rechercherPatients() {
        String critere = txtRecherche.getText().trim();
        if (!critere.isEmpty()) {
            patientsList.clear();
            patientsList.addAll(patientDAO.rechercherPatients(critere));
        }
    }

    private void ajouterPatient() {
        if (!validerChamps())
            return;

        Patient patient = new Patient(
                txtNom.getText().trim(),
                txtPrenom.getText().trim(),
                dateNaissance.getValue(),
                txtAdresse.getText().trim(),
                txtTelephone.getText().trim());

        if (patientDAO.ajouterPatient(patient)) {
            afficherMessage("Succès", "Patient ajouté avec succès!", Alert.AlertType.INFORMATION);
            chargerPatients();
            effacerChamps();
        } else {
            afficherMessage("Erreur", "Erreur lors de l'ajout du patient.", Alert.AlertType.ERROR);
        }
    }

    private void modifierPatient() {
        if (patientSelectionne == null) {
            afficherMessage("Attention", "Veuillez sélectionner un patient à modifier.", Alert.AlertType.WARNING);
            return;
        }

        if (!validerChamps())
            return;

        patientSelectionne.setNom(txtNom.getText().trim());
        patientSelectionne.setPrenom(txtPrenom.getText().trim());
        patientSelectionne.setDateNaissance(dateNaissance.getValue());
        patientSelectionne.setAdresse(txtAdresse.getText().trim());
        patientSelectionne.setTelephone(txtTelephone.getText().trim());

        if (patientDAO.modifierPatient(patientSelectionne)) {
            afficherMessage("Succès", "Patient modifié avec succès!", Alert.AlertType.INFORMATION);
            chargerPatients();
            effacerChamps();
        } else {
            afficherMessage("Erreur", "Erreur lors de la modification du patient.", Alert.AlertType.ERROR);
        }
    }

    private void supprimerPatient() {
        Patient patient = tableView.getSelectionModel().getSelectedItem();
        if (patient == null) {
            afficherMessage("Attention", "Veuillez sélectionner un patient à supprimer.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le patient ?");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer " + patient.getNomComplet() + " ?");

        if (confirmation.showAndWait().get() == ButtonType.OK) {
            if (patientDAO.supprimerPatient(patient.getIdPatient())) {
                afficherMessage("Succès", "Patient supprimé avec succès!", Alert.AlertType.INFORMATION);
                chargerPatients();
                effacerChamps();
            } else {
                afficherMessage("Erreur", "Erreur lors de la suppression du patient.", Alert.AlertType.ERROR);
            }
        }
    }

    private void afficherPatient(Patient patient) {
        patientSelectionne = patient;
        txtNom.setText(patient.getNom());
        txtPrenom.setText(patient.getPrenom());
        dateNaissance.setValue(patient.getDateNaissance());
        txtAdresse.setText(patient.getAdresse());
        txtTelephone.setText(patient.getTelephone());
    }

    private void effacerChamps() {
        txtNom.clear();
        txtPrenom.clear();
        dateNaissance.setValue(null);
        txtAdresse.clear();
        txtTelephone.clear();
        patientSelectionne = null;
        tableView.getSelectionModel().clearSelection();
    }

    private boolean validerChamps() {
        if (txtNom.getText().trim().isEmpty() || txtPrenom.getText().trim().isEmpty() ||
                dateNaissance.getValue() == null || txtTelephone.getText().trim().isEmpty()) {
            afficherMessage("Erreur", "Veuillez remplir tous les champs obligatoires!", Alert.AlertType.ERROR);
            return false;
        }
        return true;
    }

    private void afficherMessage(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
