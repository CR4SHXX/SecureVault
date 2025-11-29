# SecureVault

Gestionnaire de mots de passe académique en JavaFX.

## Prérequis
- Java 17+
- Maven
- MySQL

## Installation
1. Importer le projet comme projet Maven.
2. Exécuter le script SQL `database.sql` pour créer la base de données.
3. Configurer les accès BDD dans `src/main/java/com/securevault/database/DatabaseConnection.java`.

## Lancement
1. Lancer le serveur: `com.securevault.server.PasswordServer`
2. Lancer le client: `com.securevault.main.Main`

## Fonctionnalités
- Stockage de mots de passe (en clair, projet académique)
- Analyse de force multithreadée
- Sauvegarde via Sockets TCP
- Import/Export CSV
- Interface JavaFX moderne
# SecureVault
