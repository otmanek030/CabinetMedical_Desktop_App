# Gestion Cabinet Médical

Application desktop pour la gestion d'un cabinet médical avec JavaFX et MySQL. Implémente les patterns DAO et Singleton.

## Fonctionnalités

- **Patients** : Ajouter, modifier, supprimer et rechercher des patients
- **Médecins** : Gérer les médecins et leurs spécialités
- **Rendez-vous** : Planifier et gérer les rendez-vous avec statuts
- **Traitements** : Enregistrer les traitements et générer des rapports

## Architecture Réseau

L'application intègre une architecture client-serveur basée sur les sockets Java pour la communication réseau :

- **SocketServer** : Serveur TCP qui écoute les connexions clients et traite les requêtes
- **SocketClient** : Client TCP pour envoyer des requêtes au serveur et recevoir des réponses

Cette architecture permet la communication distribuée et facilite l'évolution vers un système multi-utilisateurs.


## Patterns de Conception

- **Singleton** : Gestion unique de la connexion à la base de données
- **DAO** : Séparation de la logique métier et de l'accès aux données

## Auteur

Projet développé dans le cadre d'un exercice pratique Java/JDBC/JavaFX

