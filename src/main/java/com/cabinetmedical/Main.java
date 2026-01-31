package com.cabinetmedical;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import com.cabinetmedical.ui.*;
import com.cabinetmedical.database.DatabaseConnection;

/**
 * Classe principale de l'application JavaFX
 * Point d'entrée de l'application de gestion du cabinet médical
 */


/**
mvn javafx:run 
 */

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Vérifier la connexion à la base de données
        if (!DatabaseConnection.getInstance().testConnection()) {
            showErrorScreen(primaryStage);
            return;
        }

        primaryStage.setTitle("Gestion Cabinet Médical");

        // Créer l'interface principale
        VBox mainLayout = createMainLayout(primaryStage);

        Scene scene = new Scene(mainLayout, 600, 500);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            DatabaseConnection.getInstance().closeConnection();
        });
        primaryStage.show();
    }

    private VBox createMainLayout(Stage primaryStage) {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #f4f4f9;");

        // Titre
        Text title = new Text("Cabinet Médical");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-fill: #2c3e50;");

        Text subtitle = new Text("Système de Gestion");
        subtitle.setFont(Font.font("Arial", 18));
        subtitle.setStyle("-fx-fill: #7f8c8d;");

        // Boutons de navigation
        Button btnPatients = createMenuButton("👥 Gestion des Patients");
        btnPatients.setOnAction(e -> new PatientView().show());

        Button btnMedecins = createMenuButton("👨‍⚕️ Gestion des Médecins");
        btnMedecins.setOnAction(e -> new MedecinView().show());

        Button btnRendezVous = createMenuButton("📅 Gestion des Rendez-vous");
        btnRendezVous.setOnAction(e -> new RendezVousView().show());

        Button btnTraitements = createMenuButton("💊 Gestion des Traitements");
        btnTraitements.setOnAction(e -> new TraitementView().show());

        Button btnQuitter = createMenuButton("🚪 Quitter");
        btnQuitter.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnQuitter.setOnAction(e -> {
            DatabaseConnection.getInstance().closeConnection();
            primaryStage.close();
        });

        layout.getChildren().addAll(title, subtitle, btnPatients, btnMedecins,
                btnRendezVous, btnTraitements, btnQuitter);

        return layout;
    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(350);
        button.setPrefHeight(50);
        button.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 16));
        button.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-background-radius: 10; -fx-cursor: hand;");

        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; " +
                "-fx-background-radius: 10; -fx-cursor: hand;"));

        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-background-radius: 10; -fx-cursor: hand;"));

        return button;
    }

    private void showErrorScreen(Stage primaryStage) {
        VBox errorLayout = new VBox(20);
        errorLayout.setPadding(new Insets(40));
        errorLayout.setAlignment(Pos.CENTER);
        errorLayout.setStyle("-fx-background-color: #f4f4f9;");

        Text errorTitle = new Text("❌ Erreur de Connexion");
        errorTitle.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        errorTitle.setStyle("-fx-fill: #e74c3c;");

        Text errorMessage = new Text(
                "Impossible de se connecter à la base de données.\n\n" +
                        "Vérifiez que :\n" +
                        "1. MySQL est installé et démarré\n" +
                        "2. La base de données 'CabinetMedical' existe\n" +
                        "3. Les identifiants dans database.properties sont corrects");
        errorMessage.setFont(Font.font("Arial", 14));
        errorMessage.setStyle("-fx-fill: #2c3e50; -fx-text-alignment: center;");

        Button btnClose = new Button("Fermer");
        btnClose.setOnAction(e -> primaryStage.close());

        errorLayout.getChildren().addAll(errorTitle, errorMessage, btnClose);

        Scene scene = new Scene(errorLayout, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
