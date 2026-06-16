# 🚗 CarRental Pro - Application de Location de Véhicules

## Technologies
- **Java 21** avec Swing (JavaFX-style dark theme)
- **SQLite** via sqlite3 CLI (base de données intégrée)
- **Architecture OOP** : Modèles, DAO, UI séparés

## Structure
```
src/
├── Main.java                     # Point d'entrée
├── database/
│   └── Database.java             # Connexion SQLite
├── models/
│   ├── Client.java               # Entité Client
│   ├── Voiture.java              # Entité Voiture
│   ├── Location.java             # Entité Location
│   └── Admin.java                # Entité Admin
├── dao/
│   ├── ClientDAO.java            # CRUD Clients
│   ├── VoitureDAO.java           # CRUD Voitures
│   ├── LocationDAO.java          # CRUD Locations
│   └── AdminDAO.java             # Auth Admin
└── ui/
    ├── LoginFrame.java           # Écran de connexion
    ├── AdminFrame.java           # Interface admin
    ├── ClientFrame.java          # Interface client
    ├── panels/
    │   ├── DashboardPanel.java   # Tableau de bord admin
    │   ├── VoituresPanel.java    # Gestion véhicules
    │   ├── ClientsPanel.java     # Gestion clients
    │   └── LocationsPanel.java   # Gestion locations
    └── dialogs/
        └── RegisterDialog.java   # Inscription client
```

## Comptes par défaut
| Rôle  | Identifiant           | Mot de passe |
|-------|-----------------------|--------------|
| Admin | admin                 | admin123     |
| Client| (créer un compte)     | -            |

## Lancement
```bash
# Option 1 : JAR (recommandé)
java -jar CarRental.jar

# Option 2 : Compilation depuis les sources
javac -d out -sourcepath src $(find src -name "*.java")
cd out && java Main
```

## Fonctionnalités

### Administration
- 📊 Tableau de bord avec statistiques en temps réel
- 🚗 CRUD complet des véhicules (ajout, modification, suppression, disponibilité)
- 👥 Gestion des clients
- 📋 Gestion des locations (créer, retour véhicule, annuler)

### Espace Client
- 🚗 Parcourir les véhicules disponibles avec filtres par catégorie
- 📅 Réserver un véhicule (calcul automatique du prix)
- 📋 Historique de ses locations
- 👤 Voir son profil

## Base de données
Le fichier `carrental.db` (SQLite) est créé automatiquement au premier lancement.
# carrent
# Carrent
