package com.cabinetmedical.ui;

import com.cabinetmedical.dao.MedecinDAO;
import com.cabinetmedical.dao.MedecinDAOImpl;
import com.cabinetmedical.model.Medecin;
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

/**
 * Interface de gestion des médecins
 */
public class MedecinView {

    private MedecinDAO medecinDAO;
    private TableView<Medecin> tableView;
    private ObservableList<Medecin> medecinsList;

    private TextField txtNom, txtSpecialite, txtTelephone, txtRecherche;
    private Medecin medecinSelectionne;

    public MedecinView() {
        this.medecinDAO = new MedecinDAOImpl();
        this.medecinsList = FXCollections.observableArrayList();
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Gestion des Médecins");

        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(10));

        // Haut
        VBox topBox = createTopSection();
        mainLayout.setTop(topBox);

        // Centre
        tableView = createTableView();
        mainLayout.setCenter(tableView);

        // Droite
        VBox formBox = createFormSection();
        mainLayout.setRight(formBox);

        // Bas
        HBox bottomBox = createBottomSection(stage);
        mainLayout.setBottom(bottomBox);

        chargerMedecins();

        Scene scene = new Scene(mainLayout, 1000, 600);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createTopSection() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        Label title = new Label("👨‍⚕️ Gestion des Médecins");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblRecherche = new Label("Rechercher:");
        txtRecherche = new TextField();
        txtRecherche.setPromptText("Nom, spécialité ou téléphone...");
        txtRecherche.setPrefWidth(300);

        Button btnRechercher = new Button("🔍 Rechercher");
        btnRechercher.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        btnRechercher.setOnAction(e -> rechercherMedecins());

        Button btnTous = new Button("Tous");
        btnTous.setOnAction(e -> chargerMedecins());

        searchBox.getChildren().addAll(lblRecherche, txtRecherche, btnRechercher, btnTous);

        vbox.getChildren().addAll(title, searchBox);
        return vbox;
    }

    private TableView<Medecin> createTableView() {
        TableView<Medecin> table = new TableView<>();
        table.setItems(medecinsList);

        TableColumn<Medecin, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idMedecin"));
        colId.setPrefWidth(50);

        TableColumn<Medecin, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(200);

        TableColumn<Medecin, String> colSpecialite = new TableColumn<>("Spécialité");
        colSpecialite.setCellValueFactory(new PropertyValueFactory<>("specialite"));
        colSpecialite.setPrefWidth(200);

        TableColumn<Medecin, String> colTelephone = new TableColumn<>("Téléphone");
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colTelephone.setPrefWidth(150);

        table.getColumns().addAll(colId, colNom, colSpecialite, colTelephone);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherMedecin(newVal);
            }
        });

        return table;
    }

    private VBox createFormSection() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setPrefWidth(320);
        vbox.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 10;");

        Label formTitle = new Label("Informations Médecin");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        txtNom = new TextField();
        txtNom.setPromptText("Nom du médecin");

        txtSpecialite = new TextField();
        txtSpecialite.setPromptText("Spécialité");

        txtTelephone = new TextField();
        txtTelephone.setPromptText("Téléphone");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnAjouter = new Button("➕ Ajouter");
        btnAjouter.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnAjouter.setOnAction(e -> ajouterMedecin());

        Button btnModifier = new Button("✏️ Modifier");
        btnModifier.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        btnModifier.setOnAction(e -> modifierMedecin());

        Button btnEffacer = new Button("🗑️ Effacer");
        btnEffacer.setOnAction(e -> effacerChamps());

        buttonBox.getChildren().addAll(btnAjouter, btnModifier, btnEffacer);

        vbox.getChildren().addAll(
                formTitle,
                new Label("Nom:"), txtNom,
                new Label("Spécialité:"), txtSpecialite,
                new Label("Téléphone:"), txtTelephone,
                buttonBox);

        return vbox;
    }

    private HBox createBottomSection(Stage stage) {
        HBox hbox = new HBox(15);
        hbox.setPadding(new Insets(15));
        hbox.setAlignment(Pos.CENTER);

        Button btnSupprimer = new Button("❌ Supprimer le médecin sélectionné");
        btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnSupprimer.setOnAction(e -> supprimerMedecin());

        Button btnFermer = new Button("🔙 Fermer");
        btnFermer.setOnAction(e -> stage.close());

        hbox.getChildren().addAll(btnSupprimer, btnFermer);
        return hbox;
    }

    private void chargerMedecins() {
        medecinsList.clear();
        medecinsList.addAll(medecinDAO.obtenirTousLesMedecins());
    }

    private void rechercherMedecins() {
        String critere = txtRecherche.getText().trim();
        if (!critere.isEmpty()) {
            medecinsList.clear();
            medecinsList.addAll(medecinDAO.rechercherMedecins(critere));
        }
    }

    private void ajouterMedecin() {
        if (!validerChamps())
            return;

        Medecin medecin = new Medecin(
                txtNom.getText().trim(),
                txtSpecialite.getText().trim(),
                txtTelephone.getText().trim());

        if (medecinDAO.ajouterMedecin(medecin)) {
            afficherMessage("Succès", "Médecin ajouté avec succès!", Alert.AlertType.INFORMATION);
            chargerMedecins();
            effacerChamps();
        } else {
            afficherMessage("Erreur", "Erreur lors de l'ajout du médecin.", Alert.AlertType.ERROR);
        }
    }

    private void modifierMedecin() {
        if (medecinSelectionne == null) {
            afficherMessage("Attention", "Veuillez sélectionner un médecin à modifier.", Alert.AlertType.WARNING);
            return;
        }

        if (!validerChamps())
            return;

        medecinSelectionne.setNom(txtNom.getText().trim());
        medecinSelectionne.setSpecialite(txtSpecialite.getText().trim());
        medecinSelectionne.setTelephone(txtTelephone.getText().trim());

        if (medecinDAO.modifierMedecin(medecinSelectionne)) {
            afficherMessage("Succès", "Médecin modifié avec succès!", Alert.AlertType.INFORMATION);
            chargerMedecins();
            effacerChamps();
        } else {
            afficherMessage("Erreur", "Erreur lors de la modification du médecin.", Alert.AlertType.ERROR);
        }
    }

    private void supprimerMedecin() {
        Medecin medecin = tableView.getSelectionModel().getSelectedItem();
        if (medecin == null) {
            afficherMessage("Attention", "Veuillez sélectionner un médecin à supprimer.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le médecin ?");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer " + medecin.getNom() + " ?");

        if (confirmation.showAndWait().get() == ButtonType.OK) {
            if (medecinDAO.supprimerMedecin(medecin.getIdMedecin())) {
                afficherMessage("Succès", "Médecin supprimé avec succès!", Alert.AlertType.INFORMATION);
                chargerMedecins();
                effacerChamps();
            } else {
                afficherMessage("Erreur", "Erreur lors de la suppression du médecin.", Alert.AlertType.ERROR);
            }
        }
    }

    private void afficherMedecin(Medecin medecin) {
        medecinSelectionne = medecin;
        txtNom.setText(medecin.getNom());
        txtSpecialite.setText(medecin.getSpecialite());
        txtTelephone.setText(medecin.getTelephone());
    }

    private void effacerChamps() {
        txtNom.clear();
        txtSpecialite.clear();
        txtTelephone.clear();
        medecinSelectionne = null;
        tableView.getSelectionModel().clearSelection();
    }

    private boolean validerChamps() {
        if (txtNom.getText().trim().isEmpty() || txtSpecialite.getText().trim().isEmpty() ||
                txtTelephone.getText().trim().isEmpty()) {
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
