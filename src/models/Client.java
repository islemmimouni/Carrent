package models;

import java.io.Serializable;

public class Client implements Serializable {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String cin;
    private String permis;
    private String motDePasse;
    private String dateInscription;

    public Client() {}

    public Client(int id, String nom, String prenom, String email, String telephone, 
                  String cin, String permis, String motDePasse, String dateInscription) {
        this.id = id; this.nom = nom; this.prenom = prenom; this.email = email;
        this.telephone = telephone; this.cin = cin; this.permis = permis;
        this.motDePasse = motDePasse; this.dateInscription = dateInscription;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getNomComplet() { return prenom + " " + nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getPermis() { return permis; }
    public void setPermis(String permis) { this.permis = permis; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getDateInscription() { return dateInscription; }
    public void setDateInscription(String dateInscription) { this.dateInscription = dateInscription; }

    @Override
    public String toString() { return getNomComplet() + " (" + cin + ")"; }
}
