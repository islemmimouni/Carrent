# 🚗 CarRental Pro - Application de Location de Véhicules

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-007396?style=for-the-badge&logo=java&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL">
  <img src="https://img.shields.io/badge/Architecture-OOP-FF6B6B?style=for-the-badge" alt="OOP">
  <img src="https://img.shields.io/badge/interface-Swing-7B68EE?style=for-the-badge" alt="Swing">
  <img src="https://img.shields.io/badge/version-1.0.0-orange?style=for-the-badge" alt="Version">
  <img src="https://img.shields.io/badge/licence-MIT-green?style=for-the-badge" alt="Licence">
</p>

<p align="center">
  <strong>Application complète de gestion de location de véhicules avec interface graphique moderne, base de données MySQL et architecture orientée objet.</strong>
</p>

<p align="center">
  <img src="https://github.com/user-attachments/assets/adfc987e-1dbf-4af2-b0f0-bb316ece82f9" alt="CarRental Pro Demo" width="800">
</p>

---

## 📖 Table des matières

- [À propos](#-à-propos)
- [Fonctionnalités](#-fonctionnalités)
- [Captures d'écran](#-captures-décran)
- [Technologies utilisées](#-technologies-utilisées)
- [Architecture du projet](#-architecture-du-projet)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Comptes par défaut](#-comptes-par-défaut)
- [Utilisation](#-utilisation)
- [Structure de la base de données](#-structure-de-la-base-de-données)
- [Guide d'utilisation](#-guide-dutilisation)
- [Contribuer](#-contribuer)
- [Feuille de route](#-feuille-de-route)
- [Licence](#-licence)
- [Contact](#-contact)

---

## 🎯 À propos

**CarRental Pro** est une application complète de gestion de location de véhicules conçue pour les agences de location automobiles. Elle offre une interface utilisateur moderne avec un thème sombre inspiré de JavaFX, une gestion efficace des clients, des véhicules et des locations, ainsi qu'un système d'authentification sécurisé.

### Objectifs du projet
- 🎯 Fournir une solution complète de gestion de location de véhicules
- 🎯 Offrir une interface utilisateur intuitive et moderne
- 🎯 Assurer une gestion robuste des données avec MySQL
- 🎯 Permettre une séparation claire des rôles (Admin/Client)
- 🎯 Maintenir une architecture propre et maintenable
- 🎯 Garantir la sécurité des données et des accès

---

## ✨ Fonctionnalités

### 👑 Administration

#### 📊 Tableau de bord
- Statistiques en temps réel (véhicules, clients, locations)
- Indicateurs de performance (taux d'occupation, revenus)
- Alertes et notifications (véhicules à entretenir, locations expirant)

#### 🚗 Gestion des véhicules
- CRUD complet (Ajout, Modification, Suppression)
- Gestion de la disponibilité (Disponible/Loué/En maintenance)
- Filtrage par catégorie, marque, prix
- Recherche rapide par marque ou modèle

#### 👥 Gestion des clients
- Consultation des profils clients
- Historique complet des locations par client
- Gestion des permis de conduire

#### 📋 Gestion des locations
- Création de contrats de location
- Retour de véhicules avec calcul des pénalités
- Annulation et modification
- Calcul automatique du prix total
- Suivi complet des locations

### 👤 Espace Client

#### 🚗 Parcourir les véhicules
- Recherche et filtres avancés
- Affichage détaillé des caractéristiques
- Disponibilité en temps réel

#### 📅 Réservation
- Interface intuitive de réservation
- Calcul automatique du prix (tarif journalier × durée)
- Vérification de disponibilité en temps réel

#### 📋 Historique
- Consultation de l'historique complet
- Détail des locations passées et en cours

#### 👤 Profil
- Consultation et modification du profil
- Gestion des documents (permis, carte d'identité)

---

## 📸 Captures d'écran

<div align="center">
  <table>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/adfc987e-1dbf-4af2-b0f0-bb316ece82f9" alt="Tableau de bord" width="400"></td>
      <td><img src="https://github.com/user-attachments/assets/adfc987e-1dbf-4af2-b0f0-bb316ece82f9" alt="Gestion des véhicules" width="400"></td>
    </tr>
    <tr>
      <td align="center"><em>Tableau de bord Admin</em></td>
      <td align="center"><em>Gestion des véhicules</em></td>
    </tr>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/adfc987e-1dbf-4af2-b0f0-bb316ece82f9" alt="Gestion des locations" width="400"></td>
      <td><img src="https://github.com/user-attachments/assets/adfc987e-1dbf-4af2-b0f0-bb316ece82f9" alt="Interface client" width="400"></td>
    </tr>
    <tr>
      <td align="center"><em>Gestion des locations</em></td>
      <td align="center"><em>Interface Client</em></td>
    </tr>
  </table>
</div>

---

## 🛠️ Technologies utilisées

| Technologie | Version | Utilisation |
|-------------|---------|-------------|
| **Java** | 21 LTS | Langage de programmation |
| **Swing** | - | Interface graphique |
| **JavaFX** | - | Thème moderne (dark theme) |
| **MySQL** | 8.0+ | Base de données relationnelle |
| **JDBC** | - | Connexion à la base de données |
| **Maven** | 3.9+ | Gestion des dépendances |
| **JUnit** | 5.10+ | Tests unitaires |

---

## 🏗️ Architecture du projet

