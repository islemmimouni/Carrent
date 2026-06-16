package models;

import java.io.Serializable;

public class Location implements Serializable {
    private int id;
    private int clientId;
    private int voitureId;
    private String dateDebut;
    private String dateFin;
    private String dateRetour;
    private double prixTotal;
    private String statut;
    // Joined fields
    private String clientNom;
    private String voitureInfo;

    public Location() {}

    public Location(int id, int clientId, int voitureId, String dateDebut, String dateFin,
                    String dateRetour, double prixTotal, String statut) {
        this.id = id; this.clientId = clientId; this.voitureId = voitureId;
        this.dateDebut = dateDebut; this.dateFin = dateFin; this.dateRetour = dateRetour;
        this.prixTotal = prixTotal; this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public int getVoitureId() { return voitureId; }
    public void setVoitureId(int voitureId) { this.voitureId = voitureId; }
    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    public String getDateRetour() { return dateRetour; }
    public void setDateRetour(String dateRetour) { this.dateRetour = dateRetour; }
    public double getPrixTotal() { return prixTotal; }
    public void setPrixTotal(double prixTotal) { this.prixTotal = prixTotal; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public String getVoitureInfo() { return voitureInfo; }
    public void setVoitureInfo(String voitureInfo) { this.voitureInfo = voitureInfo; }
}
