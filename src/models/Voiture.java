package models;

import java.io.Serializable;

public class Voiture implements Serializable {
    private int id;
    private String marque;
    private String modele;
    private String immatriculation;
    private int annee;
    private String couleur;
    private String categorie;
    private double prixParJour;
    private boolean disponible;
    private int kilometrage;
    private String carburant;

    public Voiture() {}

    public Voiture(int id, String marque, String modele, String immatriculation, int annee,
                   String couleur, String categorie, double prixParJour, boolean disponible, int kilometrage, String carburant) {
        this.id = id; this.marque = marque; this.modele = modele; this.immatriculation = immatriculation;
        this.annee = annee; this.couleur = couleur; this.categorie = categorie;
        this.prixParJour = prixParJour; this.disponible = disponible;
        this.kilometrage = kilometrage; this.carburant = carburant;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }
    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public double getPrixParJour() { return prixParJour; }
    public void setPrixParJour(double prixParJour) { this.prixParJour = prixParJour; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public int getKilometrage() { return kilometrage; }
    public void setKilometrage(int kilometrage) { this.kilometrage = kilometrage; }
    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }
    public String getNomComplet() { return marque + " " + modele + " (" + annee + ")"; }

    @Override
    public String toString() { return marque + " " + modele + " - " + immatriculation; }
}
