package com.cabinetmedical.ui;

import com.cabinetmedical.dao.*;
import com.cabinetmedical.model.*;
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

import java.time.LocalDateTime;

/**
 * Interface de gestion des traitements
 */
public class TraitementView {

    private TraitementDAO traitementDAO;
    private PatientDAO patientDAO;
    private MedecinDAO medecinDAO;

    private TableView<Traitement> tableView;
    private ObservableList<Traitement> traitementsList;

    private TextArea txtDescription;
    private TextField txtCout;
    private ComboBox<Patient> comboPatients;
    private ComboBox<Medecin> comboMedecins;

    private Traitement traitementSelectionne;

    public TraitementView() {
        this.traitementDAO = new TraitementDAOImpl();
        this.patientDAO = new PatientDAOImpl();
        this.medecinDAO = new MedecinDAOImpl();
        this.traitementsList = FXCollections.observableArrayList();
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Gestion des Traitements");

        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(10));

        VBox topBox = createTopSection();
        mainLayout.setTop(topBox);

        tableView = createTableView();
        mainLayout.setCenter(tableView);

        VBox formBox = createFormSection();
        mainLayout.setRight(formBox);

        HBox bottomBox = createBottomSection(stage);
        mainLayout.setBottom(bottomBox);

        chargerTraitements();

        Scene scene = new Scene(mainLayout, 1300, 700);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createTopSection() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        Label title = new Label("💊 Gestion des Traitements");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        vbox.getChildren().add(title);
        return vbox;
    }

    private TableView<Traitement> createTableView() {
        TableView<Traitement> table = new TableView<>();
        table.setItems(traitementsList);

        TableColumn<Traitement, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idTraitement"));
        colId.setPrefWidth(50);

        TableColumn<Traitement, String> colDescription = new TableColumn<>("Description");
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDescription.setPrefWidth(300);

        TableColumn<Traitement, Double> colCout = new TableColumn<>("Coût (DH)");
        colCout.setCellValueFactory(new PropertyValueFactory<>("cout"));
        colCout.setPrefWidth(100);

        TableColumn<Traitement, String> colPatient = new TableColumn<>("Patient");
        colPatient.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPatientComplet()));
        colPatient.setPrefWidth(200);

        TableColumn<Traitement, String> colMedecin = new TableColumn<>("Médecin");
        colMedecin.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMedecinComplet()));
        colMedecin.setPrefWidth(250);

        TableColumn<Traitement, LocalDateTime> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateTraitement"));
        colDate.setPrefWidth(180);

        table.getColumns().addAll(colId, colDescription, colCout, colPatient, colMedecin, colDate);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherTraitement(newVal);
            }
        });

        return table;
    }

    private VBox createFormSection() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setPrefWidth(350);
        vbox.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 10;");

        Label formTitle = new Label("Nouveau Traitement");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Description
        txtDescription = new TextArea();
        txtDescription.setPromptText("Description du traitement");
        txtDescription.setPrefRowCount(4);
        txtDescription.setWrapText(true);

        // Coût
        txtCout = new TextField();
        txtCout.setPromptText("Coût en DH");

        // Patient
        comboPatients = new ComboBox<>();
        comboPatients.setPrefWidth(310);
        chargerPatients();

        // Médecin
        comboMedecins = new ComboBox<>();
        comboMedecins.setPrefWidth(310);
        chargerMedecins();

        // Boutons d'action
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnAjouter = new Button("➕ Ajouter");
        btnAjouter.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnAjouter.setOnAction(e -> ajouterTraitement());

        Button btnModifier = new Button("✏️ Modifier");
        btnModifier.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        btnModifier.setOnAction(e -> modifierTraitement());

        Button btnEffacer = new Button("🗑️ Effacer");
        btnEffacer.setOnAction(e -> effacerChamps());

        buttonBox.getChildren().addAll(btnAjouter, btnModifier, btnEffacer);

        // Rapport
        Button btnRapport = new Button("📊 Rapport Patient");
        btnRapport.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");
        btnRapport.setPrefWidth(310);
        btnRapport.setOnAction(e -> genererRapport());

        vbox.getChildren().addAll(
                formTitle,
                new Label("Description:"), txtDescription,
                new Label("Coût (DH):"), txtCout,
                new Label("Patient:"), comboPatients,
                new Label("Médecin:"), comboMedecins,
                buttonBox,
                new Separator(),
                btnRapport);

        return vbox;
    }

    private HBox createBottomSection(Stage stage) {
        HBox hbox = new HBox(15);
        hbox.setPadding(new Insets(15));
        hbox.setAlignment(Pos.CENTER);

        Button btnSupprimer = new Button("❌ Supprimer le traitement sélectionné");
        btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnSupprimer.setOnAction(e -> supprimerTraitement());

        Button btnFermer = new Button("🔙 Fermer");
        btnFermer.setOnAction(e -> stage.close());

        hbox.getChildren().addAll(btnSupprimer, btnFermer);
        return hbox;
    }

    private void chargerTraitements() {
        traitementsList.clear();
        traitementsList.addAll(traitementDAO.obtenirTousLesTraitements());
    }

    private void chargerPatients() {
        comboPatients.getItems().clear();
        comboPatients.getItems().addAll(patientDAO.obtenirTousLesPatients());
    }

    private void chargerMedecins() {
        comboMedecins.getItems().clear();
        comboMedecins.getItems().addAll(medecinDAO.obtenirTousLesMedecins());
    }

    private void ajouterTraitement() {
        if (!validerChamps())
            return;

        try {
            double cout = Double.parseDouble(txtCout.getText().trim());

            Traitement traitement = new Traitement(
                    txtDescription.getText().trim(),
                    cout,
                    comboPatients.getValue().getIdPatient(),
                    comboMedecins.getValue().getIdMedecin());

            if (traitementDAO.ajouterTraitement(traitement)) {
                afficherMessage("Succès", "Traitement ajouté avec succès!", Alert.AlertType.INFORMATION);
                chargerTraitements();
                effacerChamps();
            } else {
                afficherMessage("Erreur", "Erreur lors de l'ajout du traitement.", Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            afficherMessage("Erreur", "Le coût doit être un nombre valide!", Alert.AlertType.ERROR);
        }
    }

    private void modifierTraitement() {
        if (traitementSelectionne == null) {
            afficherMessage("Attention", "Veuillez sélectionner un traitement à modifier.", Alert.AlertType.WARNING);
            return;
        }

        if (!validerChamps())
            return;

        try {
            double cout = Double.parseDouble(txtCout.getText().trim());

            traitementSelectionne.setDescription(txtDescription.getText().trim());
            traitementSelectionne.setCout(cout);
            traitementSelectionne.setIdPatient(comboPatients.getValue().getIdPatient());
            traitementSelectionne.setIdMedecin(comboMedecins.getValue().getIdMedecin());

            if (traitementDAO.modifierTraitement(traitementSelectionne)) {
                afficherMessage("Succès", "Traitement modifié avec succès!", Alert.AlertType.INFORMATION);
                chargerTraitements();
                effacerChamps();
            } else {
                afficherMessage("Erreur", "Erreur lors de la modification du traitement.", Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            afficherMessage("Erreur", "Le coût doit être un nombre valide!", Alert.AlertType.ERROR);
        }
    }

    private void supprimerTraitement() {
        Traitement traitement = tableView.getSelectionModel().getSelectedItem();
        if (traitement == null) {
            afficherMessage("Attention", "Veuillez sélectionner un traitement à supprimer.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le traitement ?");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer ce traitement ?");

        if (confirmation.showAndWait().get() == ButtonType.OK) {
            if (traitementDAO.supprimerTraitement(traitement.getIdTraitement())) {
                afficherMessage("Succès", "Traitement supprimé avec succès!", Alert.AlertType.INFORMATION);
                chargerTraitements();
                effacerChamps();
            } else {
                afficherMessage("Erreur", "Erreur lors de la suppression du traitement.", Alert.AlertType.ERROR);
            }
        }
    }

    private void genererRapport() {
        Patient patient = comboPatients.getValue();
        if (patient == null) {
            afficherMessage("Attention", "Veuillez sélectionner un patient.", Alert.AlertType.WARNING);
            return;
        }

        var traitements = traitementDAO.obtenirTraitementsParPatient(patient.getIdPatient());
        double coutTotal = traitementDAO.calculerCoutTotalPatient(patient.getIdPatient());

        StringBuilder rapport = new StringBuilder();
        rapport.append("═══════════════════════════════════════\n");
        rapport.append("  RAPPORT DES TRAITEMENTS\n");
        rapport.append("═══════════════════════════════════════\n\n");
        rapport.append("Patient: ").append(patient.getNomComplet()).append("\n");
        rapport.append("Nombre de traitements: ").append(traitements.size()).append("\n");
        rapport.append("Coût total: ").append(String.format("%.2f DH", coutTotal)).append("\n\n");
        rapport.append("───────────────────────────────────────\n");
        rapport.append("Détails des traitements:\n");
        rapport.append("───────────────────────────────────────\n\n");

        for (Traitement t : traitements) {
            rapport.append("• ").append(t.getDescription()).append("\n");
            rapport.append("  Médecin: ").append(t.getMedecinComplet()).append("\n");
            rapport.append("  Coût: ").append(String.format("%.2f DH", t.getCout())).append("\n");
            rapport.append("  Date: ").append(t.getDateTraitement()).append("\n\n");
        }

        // Afficher le rapport dans une nouvelle fenêtre
        Alert rapportDialog = new Alert(Alert.AlertType.INFORMATION);
        rapportDialog.setTitle("Rapport des Traitements");
        rapportDialog.setHeaderText("Rapport pour " + patient.getNomComplet());

        TextArea textArea = new TextArea(rapport.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefWidth(600);
        textArea.setPrefHeight(500);

        rapportDialog.getDialogPane().setContent(textArea);
        rapportDialog.showAndWait();
    }

    private void afficherTraitement(Traitement traitement) {
        traitementSelectionne = traitement;
        txtDescription.setText(traitement.getDescription());
        txtCout.setText(String.valueOf(traitement.getCout()));

        // Sélectionner le patient
        for (Patient p : comboPatients.getItems()) {
            if (p.getIdPatient() == traitement.getIdPatient()) {
                comboPatients.setValue(p);
                break;
            }
        }

        // Sélectionner le médecin
        for (Medecin m : comboMedecins.getItems()) {
            if (m.getIdMedecin() == traitement.getIdMedecin()) {
                comboMedecins.setValue(m);
                break;
            }
        }
    }

    private void effacerChamps() {
        txtDescription.clear();
        txtCout.clear();
        comboPatients.setValue(null);
        comboMedecins.setValue(null);
        traitementSelectionne = null;
        tableView.getSelectionModel().clearSelection();
    }

    private boolean validerChamps() {
        if (txtDescription.getText().trim().isEmpty() || txtCout.getText().trim().isEmpty() ||
                comboPatients.getValue() == null || comboMedecins.getValue() == null) {
            afficherMessage("Erreur", "Veuillez remplir tous les champs!", Alert.AlertType.ERROR);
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
