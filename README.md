# 🏥 Gestion Cabinet Médical

## 📋 Description du Projet

Application JavaFX complète pour la gestion d'un cabinet médical, développée avec JDBC pour la persistance des données. Ce projet implémente les patterns de conception **DAO** (Data Access Object) et **Singleton** pour une architecture robuste et maintenable.

## ✨ Fonctionnalités

### 1. Gestion des Patients 👥
- ✅ Ajouter un nouveau patient
- ✅ Modifier les informations d'un patient existant
- ✅ Supprimer un patient
- ✅ Rechercher des patients par nom, prénom ou téléphone
- ✅ Visualiser tous les patients dans un tableau interactif

### 2. Gestion des Médecins 👨‍⚕️
- ✅ Ajouter un médecin avec sa spécialité
- ✅ Mettre à jour les informations des médecins
- ✅ Lister tous les médecins disponibles
- ✅ Rechercher par nom ou spécialité

### 3. Planification des Rendez-vous 📅
- ✅ Enregistrer un rendez-vous (date, heure, patient, médecin)
- ✅ Afficher les rendez-vous d'un patient ou d'un médecin
- ✅ Modifier ou supprimer un rendez-vous
- ✅ Gérer le statut des rendez-vous (Planifié, Confirmé, Terminé, Annulé)

### 4. Gestion des Traitements 💊
- ✅ Associer des traitements aux patients
- ✅ Enregistrer le coût et la description du traitement
- ✅ Générer un rapport détaillé des traitements d'un patient
- ✅ Calculer le coût total des traitements

## 🏗️ Architecture du Projet

```
proj/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── cabinetmedical/
│   │   │           ├── Main.java                    # Point d'entrée
│   │   │           ├── database/
│   │   │           │   └── DatabaseConnection.java  # Singleton
│   │   │           ├── model/
│   │   │           │   ├── Patient.java
│   │   │           │   ├── Medecin.java
│   │   │           │   ├── RendezVous.java
│   │   │           │   └── Traitement.java
│   │   │           ├── dao/
│   │   │           │   ├── PatientDAO.java          # Interface
│   │   │           │   ├── PatientDAOImpl.java      # Implémentation
│   │   │           │   ├── MedecinDAO.java
│   │   │           │   ├── MedecinDAOImpl.java
│   │   │           │   ├── RendezVousDAO.java
│   │   │           │   ├── RendezVousDAOImpl.java
│   │   │           │   ├── TraitementDAO.java
│   │   │           │   └── TraitementDAOImpl.java
│   │   │           └── ui/
│   │   │               ├── PatientView.java
│   │   │               ├── MedecinView.java
│   │   │               ├── RendezVousView.java
│   │   │               └── TraitementView.java
│   │   └── resources/
│   │       ├── database.properties
│   │       └── style.css
├── database.sql                                      # Script SQL
├── pom.xml                                           # Configuration Maven
└── README.md                                         # Ce fichier
```

## 🗄️ Modèle de Base de Données

### Diagramme Relationnel

```
┌─────────────────────────┐
│      PATIENTS           │
├─────────────────────────┤
│ id_patient (PK)         │
│ nom                     │
│ prenom                  │
│ date_naissance          │
│ adresse                 │
│ telephone (UNIQUE)      │
└─────────────────────────┘
          │
          │ 1:N
          ▼
┌─────────────────────────┐          ┌─────────────────────────┐
│    RENDEZVOUS           │   N:1    │      MEDECINS           │
├─────────────────────────┤◄─────────├─────────────────────────┤
│ id_rdv (PK)             │          │ id_medecin (PK)         │
│ date                    │          │ nom                     │
│ id_patient (FK)         │          │ specialite              │
│ id_medecin (FK)         │          │ telephone (UNIQUE)      │
│ statut                  │          └─────────────────────────┘
└─────────────────────────┘                    │
          │                                    │ 1:N
          │ 1:N                                ▼
          ▼                          ┌─────────────────────────┐
┌─────────────────────────┐          │     TRAITEMENTS         │
│     TRAITEMENTS         │◄─────────├─────────────────────────┤
├─────────────────────────┤   N:1    │ id_traitement (PK)      │
│ id_traitement (PK)      │          │ description             │
│ description             │          │ cout                    │
│ cout                    │          │ id_patient (FK)         │
│ id_patient (FK)         │          │ id_medecin (FK)         │
│ id_medecin (FK)         │          │ date_traitement         │
│ date_traitement         │          └─────────────────────────┘
└─────────────────────────┘
```

### Relations
- **Patients** 1:N **RendezVous** (Un patient peut avoir plusieurs rendez-vous)
- **Medecins** 1:N **RendezVous** (Un médecin peut avoir plusieurs rendez-vous)
- **Patients** 1:N **Traitements** (Un patient peut avoir plusieurs traitements)
- **Medecins** 1:N **Traitements** (Un médecin peut prescrire plusieurs traitements)

## 🚀 Installation et Exécution

### Prérequis

- **Java 17** ou supérieur
- **Maven 3.6+**
- **MySQL 8.0+**
- **JavaFX 21** (inclus via Maven)

### Étape 1: Installation de MySQL

1. Téléchargez et installez MySQL depuis [mysql.com](https://dev.mysql.com/downloads/)
2. Démarrez le serveur MySQL
3. Créez un utilisateur avec les privilèges nécessaires

### Étape 2: Création de la Base de Données

```bash
# Connectez-vous à MySQL
mysql -u root -p

# Exécutez le script SQL fourni
source database.sql

# Ou manuellement:
mysql -u root -p < database.sql
```

### Étape 3: Configuration de la Connexion

Modifiez le fichier `src/main/resources/database.properties` :

```properties
db.url=jdbc:mysql://localhost:3306/CabinetMedical?useSSL=false&serverTimezone=UTC
db.driver=com.mysql.cj.jdbc.Driver
db.username=root          # ← Votre nom d'utilisateur MySQL
db.password=              # ← Votre mot de passe MySQL
```

### Étape 4: Compilation et Exécution

#### Avec Maven:

```bash
# Compiler le projet
mvn clean compile

# Exécuter l'application
mvn javafx:run

# Créer un JAR exécutable
mvn clean package
```

#### Avec un IDE (IntelliJ IDEA / Eclipse):

1. Importez le projet Maven
2. Attendez que les dépendances soient téléchargées
3. Exécutez la classe `Main.java`

## 📊 Patterns de Conception Utilisés

### 1. **Singleton Pattern** 🔒
Classe: `DatabaseConnection`

```java
// Une seule instance de connexion pour toute l'application
DatabaseConnection connection = DatabaseConnection.getInstance();
```

**Avantages:**
- Économie de ressources
- Gestion centralisée de la connexion
- Thread-safe avec double-checked locking

### 2. **DAO Pattern** 📦
Interfaces: `PatientDAO`, `MedecinDAO`, `RendezVousDAO`, `TraitementDAO`

**Avantages:**
- Séparation de la logique métier et de l'accès aux données
- Facilité de maintenance et de test
- Possibilité de changer de base de données facilement

## 🎨 Interface Utilisateur

### Écran Principal
Menu avec accès aux 4 modules principaux:
- 👥 Gestion des Patients
- 👨‍⚕️ Gestion des Médecins
- 📅 Gestion des Rendez-vous
- 💊 Gestion des Traitements

### Fonctionnalités Communes
- ✅ Tableaux interactifs avec tri
- ✅ Formulaires de saisie validés
- ✅ Recherche en temps réel
- ✅ Messages de confirmation/erreur
- ✅ Design moderne et responsive

## 🧪 Gestion des Transactions

Le projet utilise JDBC pour garantir la cohérence des données:

```java
try {
    connection.setAutoCommit(false);
    // Opérations multiples
    connection.commit();
} catch (SQLException e) {
    connection.rollback();
}
```

## 📝 Données de Test

Le script SQL inclut des données de démonstration:
- 5 patients
- 5 médecins (différentes spécialités)
- 5 rendez-vous
- 5 traitements

## ⚠️ Gestion des Erreurs

- ✅ Validation des champs de saisie
- ✅ Messages d'erreur explicites
- ✅ Gestion des exceptions SQL
- ✅ Vérification de la connexion à la base de données
- ✅ Contraintes d'intégrité référentielle

## 📚 Technologies Utilisées

| Technologie | Version | Usage |
|------------|---------|-------|
| Java | 17 | Langage de programmation |
| JavaFX | 21 | Interface graphique |
| MySQL | 8.0+ | Base de données |
| JDBC | 8.2.0 | Connecteur MySQL |
| Maven | 3.6+ | Gestion de dépendances |

## 🔧 Dépannage

### Problème: "Connexion refusée"
**Solution:** Vérifiez que MySQL est démarré et que les identifiants dans `database.properties` sont corrects.

### Problème: "Table doesn't exist"
**Solution:** Exécutez le script `database.sql` pour créer les tables.

### Problème: "Driver not found"
**Solution:** Exécutez `mvn clean install` pour télécharger les dépendances.

### Problème: "JavaFX runtime components are missing"
**Solution:** Assurez-vous d'utiliser `mvn javafx:run` et non `java -jar`.

## 👨‍💻 Auteur

**Projet de Gestion Cabinet Médical**  
Développé dans le cadre d'un exercice pratique Java/JDBC/JavaFX

## 📄 Licence

Ce projet est fourni à des fins éducatives.

---

## 🎯 Critères d'Évaluation Couverts

✅ **Qualité du code**
- Utilisation correcte de JDBC
- Gestion des exceptions avec try-catch
- Structure propre avec séparation des responsabilités

✅ **Fonctionnalité CRUD**
- Create, Read, Update, Delete pour toutes les entités
- Opérations de recherche avancées

✅ **Patterns de Conception**
- ✅ Pattern DAO implémenté pour chaque entité
- ✅ Pattern Singleton pour la connexion DB

✅ **Cohérence des données**
- Respect des clés étrangères
- Contraintes d'intégrité
- Gestion des transactions

✅ **Documentation**
- README complet
- Commentaires dans le code
- Guide d'installation et d'utilisation

---

**Bon développement ! 🚀**
