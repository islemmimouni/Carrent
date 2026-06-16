package models;

public class Admin {
    private int id;
    private String username;
    private String motDePasse;
    private String nom;
    private String email;

    public Admin() {}
    public Admin(int id, String username, String motDePasse, String nom, String email) {
        this.id = id; this.username = username; this.motDePasse = motDePasse;
        this.nom = nom; this.email = email;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
