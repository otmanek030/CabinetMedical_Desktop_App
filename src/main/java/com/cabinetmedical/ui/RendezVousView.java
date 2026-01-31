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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Interface de gestion des rendez-vous
 */
public class RendezVousView {

    private RendezVousDAO rendezVousDAO;
    private PatientDAO patientDAO;
    private MedecinDAO medecinDAO;

    private TableView<RendezVous> tableView;
    private ObservableList<RendezVous> rendezVousList;

    private DatePicker datePickerRdv;
    private ComboBox<String> comboHeures, comboMinutes;
    private ComboBox<Patient> comboPatients;
    private ComboBox<Medecin> comboMedecins;
    private ComboBox<String> comboStatut;

    private RendezVous rendezVousSelectionne;

    public RendezVousView() {
        this.rendezVousDAO = new RendezVousDAOImpl();
        this.patientDAO = new PatientDAOImpl();
        this.medecinDAO = new MedecinDAOImpl();
        this.rendezVousList = FXCollections.observableArrayList();
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Gestion des Rendez-vous");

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

        chargerRendezVous();

        Scene scene = new Scene(mainLayout, 1200, 700);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createTopSection() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        Label title = new Label("📅 Gestion des Rendez-vous");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        vbox.getChildren().add(title);
        return vbox;
    }

    private TableView<RendezVous> createTableView() {
        TableView<RendezVous> table = new TableView<>();
        table.setItems(rendezVousList);

        TableColumn<RendezVous, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idRdv"));
        colId.setPrefWidth(50);

        TableColumn<RendezVous, LocalDateTime> colDate = new TableColumn<>("Date et Heure");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setPrefWidth(180);

        TableColumn<RendezVous, String> colPatient = new TableColumn<>("Patient");
        colPatient.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPatientComplet()));
        colPatient.setPrefWidth(200);

        TableColumn<RendezVous, String> colMedecin = new TableColumn<>("Médecin");
        colMedecin.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMedecinComplet()));
        colMedecin.setPrefWidth(250);

        TableColumn<RendezVous, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setPrefWidth(120);

        table.getColumns().addAll(colId, colDate, colPatient, colMedecin, colStatut);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherRendezVous(newVal);
            }
        });

        return table;
    }

    private VBox createFormSection() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setPrefWidth(350);
        vbox.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 10;");

        Label formTitle = new Label("Nouveau Rendez-vous");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Date
        datePickerRdv = new DatePicker();
        datePickerRdv.setPromptText("Date du rendez-vous");
        datePickerRdv.setPrefWidth(310);

        // Heure
        HBox timeBox = new HBox(10);
        comboHeures = new ComboBox<>();
        for (int i = 8; i <= 18; i++) {
            comboHeures.getItems().add(String.format("%02d", i));
        }
        comboHeures.setPromptText("HH");
        comboHeures.setPrefWidth(80);

        Label lblSeparator = new Label(":");
        lblSeparator.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        comboMinutes = new ComboBox<>();
        comboMinutes.getItems().addAll("00", "15", "30", "45");
        comboMinutes.setPromptText("MM");
        comboMinutes.setPrefWidth(80);

        timeBox.getChildren().addAll(new Label("Heure:"), comboHeures, lblSeparator, comboMinutes);

        // Patient
        comboPatients = new ComboBox<>();
        comboPatients.setPrefWidth(310);
        chargerPatients();

        // Médecin
        comboMedecins = new ComboBox<>();
        comboMedecins.setPrefWidth(310);
        chargerMedecins();

        // Statut
        comboStatut = new ComboBox<>();
        comboStatut.getItems().addAll("Planifié", "Confirmé", "Terminé", "Annulé");
        comboStatut.setValue("Planifié");
        comboStatut.setPrefWidth(310);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnAjouter = new Button("➕ Ajouter");
        btnAjouter.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnAjouter.setOnAction(e -> ajouterRendezVous());

        Button btnModifier = new Button("✏️ Modifier");
        btnModifier.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        btnModifier.setOnAction(e -> modifierRendezVous());

        Button btnEffacer = new Button("🗑️ Effacer");
        btnEffacer.setOnAction(e -> effacerChamps());

        buttonBox.getChildren().addAll(btnAjouter, btnModifier, btnEffacer);

        vbox.getChildren().addAll(
                formTitle,
                new Label("Date:"), datePickerRdv,
                timeBox,
                new Label("Patient:"), comboPatients,
                new Label("Médecin:"), comboMedecins,
                new Label("Statut:"), comboStatut,
                buttonBox);

        return vbox;
    }

    private HBox createBottomSection(Stage stage) {
        HBox hbox = new HBox(15);
        hbox.setPadding(new Insets(15));
        hbox.setAlignment(Pos.CENTER);

        Button btnSupprimer = new Button("❌ Supprimer le rendez-vous sélectionné");
        btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnSupprimer.setOnAction(e -> supprimerRendezVous());

        Button btnFermer = new Button("🔙 Fermer");
        btnFermer.setOnAction(e -> stage.close());

        hbox.getChildren().addAll(btnSupprimer, btnFermer);
        return hbox;
    }

    private void chargerRendezVous() {
        rendezVousList.clear();
        rendezVousList.addAll(rendezVousDAO.obtenirTousLesRendezVous());
    }

    private void chargerPatients() {
        comboPatients.getItems().clear();
        comboPatients.getItems().addAll(patientDAO.obtenirTousLesPatients());
    }

    private void chargerMedecins() {
        comboMedecins.getItems().clear();
        comboMedecins.getItems().addAll(medecinDAO.obtenirTousLesMedecins());
    }

    private void ajouterRendezVous() {
        if (!validerChamps())
            return;

        LocalDate date = datePickerRdv.getValue();
        int heure = Integer.parseInt(comboHeures.getValue());
        int minute = Integer.parseInt(comboMinutes.getValue());
        LocalDateTime dateTime = LocalDateTime.of(date, LocalTime.of(heure, minute));

        Patient patient = comboPatients.getValue();
        Medecin medecin = comboMedecins.getValue();

        RendezVous rdv = new RendezVous(
                dateTime,
                patient.getIdPatient(),
                medecin.getIdMedecin(),
                comboStatut.getValue());

        if (rendezVousDAO.ajouterRendezVous(rdv)) {
            afficherMessage("Succès", "Rendez-vous ajouté avec succès!", Alert.AlertType.INFORMATION);
            chargerRendezVous();
            effacerChamps();
        } else {
            afficherMessage("Erreur", "Erreur lors de l'ajout du rendez-vous.", Alert.AlertType.ERROR);
        }
    }

    private void modifierRendezVous() {
        if (rendezVousSelectionne == null) {
            afficherMessage("Attention", "Veuillez sélectionner un rendez-vous à modifier.", Alert.AlertType.WARNING);
            return;
        }

        if (!validerChamps())
            return;

        LocalDate date = datePickerRdv.getValue();
        int heure = Integer.parseInt(comboHeures.getValue());
        int minute = Integer.parseInt(comboMinutes.getValue());
        LocalDateTime dateTime = LocalDateTime.of(date, LocalTime.of(heure, minute));

        rendezVousSelectionne.setDate(dateTime);
        rendezVousSelectionne.setIdPatient(comboPatients.getValue().getIdPatient());
        rendezVousSelectionne.setIdMedecin(comboMedecins.getValue().getIdMedecin());
        rendezVousSelectionne.setStatut(comboStatut.getValue());

        if (rendezVousDAO.modifierRendezVous(rendezVousSelectionne)) {
            afficherMessage("Succès", "Rendez-vous modifié avec succès!", Alert.AlertType.INFORMATION);
            chargerRendezVous();
            effacerChamps();
        } else {
            afficherMessage("Erreur", "Erreur lors de la modification du rendez-vous.", Alert.AlertType.ERROR);
        }
    }

    private void supprimerRendezVous() {
        RendezVous rdv = tableView.getSelectionModel().getSelectedItem();
        if (rdv == null) {
            afficherMessage("Attention", "Veuillez sélectionner un rendez-vous à supprimer.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le rendez-vous ?");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer ce rendez-vous ?");

        if (confirmation.showAndWait().get() == ButtonType.OK) {
            if (rendezVousDAO.supprimerRendezVous(rdv.getIdRdv())) {
                afficherMessage("Succès", "Rendez-vous supprimé avec succès!", Alert.AlertType.INFORMATION);
                chargerRendezVous();
                effacerChamps();
            } else {
                afficherMessage("Erreur", "Erreur lors de la suppression du rendez-vous.", Alert.AlertType.ERROR);
            }
        }
    }

    private void afficherRendezVous(RendezVous rdv) {
        rendezVousSelectionne = rdv;
        datePickerRdv.setValue(rdv.getDate().toLocalDate());
        comboHeures.setValue(String.format("%02d", rdv.getDate().getHour()));
        comboMinutes.setValue(String.format("%02d", rdv.getDate().getMinute()));

        // Sélectionner le patient
        for (Patient p : comboPatients.getItems()) {
            if (p.getIdPatient() == rdv.getIdPatient()) {
                comboPatients.setValue(p);
                break;
            }
        }

        // Sélectionner le médecin
        for (Medecin m : comboMedecins.getItems()) {
            if (m.getIdMedecin() == rdv.getIdMedecin()) {
                comboMedecins.setValue(m);
                break;
            }
        }

        comboStatut.setValue(rdv.getStatut());
    }

    private void effacerChamps() {
        datePickerRdv.setValue(null);
        comboHeures.setValue(null);
        comboMinutes.setValue(null);
        comboPatients.setValue(null);
        comboMedecins.setValue(null);
        comboStatut.setValue("Planifié");
        rendezVousSelectionne = null;
        tableView.getSelectionModel().clearSelection();
    }

    private boolean validerChamps() {
        if (datePickerRdv.getValue() == null || comboHeures.getValue() == null ||
                comboMinutes.getValue() == null || comboPatients.getValue() == null ||
                comboMedecins.getValue() == null) {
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
