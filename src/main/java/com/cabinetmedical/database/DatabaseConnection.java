package com.cabinetmedical.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Classe Singleton pour gérer la connexion à la base de données
 * Utilise le pattern Singleton pour garantir une seule instance de connexion
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private String url;
    private String username;
    private String password;

    /**
     * Constructeur privé pour empêcher l'instanciation directe
     */
    private DatabaseConnection() {
        try {
            // Charger les propriétés depuis le fichier de configuration
            Properties props = loadProperties();

            this.url = props.getProperty("db.url");
            this.username = props.getProperty("db.username");
            this.password = props.getProperty("db.password");

            // Charger le driver MySQL
            Class.forName(props.getProperty("db.driver"));

            // Établir la connexion
            this.connection = DriverManager.getConnection(url, username, password);

            System.out.println("✓ Connexion à la base de données établie avec succès");

        } catch (ClassNotFoundException e) {
            System.err.println("✗ Driver MySQL non trouvé");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("✗ Erreur de connexion à la base de données");
            System.err.println("  Vérifiez que MySQL est démarré et que les identifiants sont corrects");
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("✗ Erreur de chargement du fichier de configuration");
            e.printStackTrace();
        }
    }

    /**
     * Charge les propriétés de configuration depuis database.properties
     */
    private Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new IOException("Fichier database.properties non trouvé");
            }
            props.load(input);
        }
        return props;
    }

    /**
     * Retourne l'instance unique de DatabaseConnection
     * Pattern Singleton
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Retourne la connexion active à la base de données
     */
    public Connection getConnection() {
        try {
            // Vérifier si la connexion est toujours valide
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(url, username, password);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération de la connexion");
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Ferme la connexion à la base de données
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Connexion à la base de données fermée");
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la fermeture de la connexion");
            e.printStackTrace();
        }
    }

    /**
     * Teste la connexion à la base de données
     */
    public boolean testConnection() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Réinitialise l'instance (utile pour les tests)
     */
    public static void resetInstance() {
        if (instance != null) {
            instance.closeConnection();
            instance = null;
        }
    }
}
