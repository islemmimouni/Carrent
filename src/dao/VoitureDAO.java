package dao;

import models.Voiture;
import database.Database;
import java.sql.*;
import java.util.*;

public class VoitureDAO {

    public List<Voiture> findAll() {
        List<Voiture> list = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM voitures");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Voiture> findDisponibles() {
        List<Voiture> list = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM voitures WHERE disponible = 1"
            );
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Voiture findById(int id) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM voitures WHERE id = ?"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return map(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Voiture v) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO voitures(marque,modele,immatriculation,annee,couleur,categorie,prix_par_jour,disponible,kilometrage,carburant) VALUES(?,?,?,?,?,?,?,?,?,?)"
            );
            ps.setString(1, v.getMarque());
            ps.setString(2, v.getModele());
            ps.setString(3, v.getImmatriculation());
            ps.setInt(4, v.getAnnee());
            ps.setString(5, v.getCouleur());
            ps.setString(6, v.getCategorie());
            ps.setDouble(7, v.getPrixParJour());
            ps.setBoolean(8, v.isDisponible());
            ps.setInt(9, v.getKilometrage());
            ps.setString(10, v.getCarburant());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Voiture v) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE voitures SET marque=?, modele=?, immatriculation=?, annee=?, couleur=?, categorie=?, prix_par_jour=?, disponible=?, kilometrage=?, carburant=? WHERE id=?"
            );
            ps.setString(1, v.getMarque());
            ps.setString(2, v.getModele());
            ps.setString(3, v.getImmatriculation());
            ps.setInt(4, v.getAnnee());
            ps.setString(5, v.getCouleur());
            ps.setString(6, v.getCategorie());
            ps.setDouble(7, v.getPrixParJour());
            ps.setBoolean(8, v.isDisponible());
            ps.setInt(9, v.getKilometrage());
            ps.setString(10, v.getCarburant());
            ps.setInt(11, v.getId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM voitures WHERE id=?"
            );
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean setDisponible(int id, boolean disponible) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE voitures SET disponible=? WHERE id=?"
            );
            ps.setBoolean(1, disponible);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public int count() {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM voitures");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countDisponibles() {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM voitures WHERE disponible=1"
            );
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Voiture map(ResultSet rs) throws SQLException {
        return new Voiture(
                rs.getInt("id"),
                rs.getString("marque"),
                rs.getString("modele"),
                rs.getString("immatriculation"),
                rs.getInt("annee"),
                rs.getString("couleur"),
                rs.getString("categorie"),
                rs.getDouble("prix_par_jour"),
                rs.getBoolean("disponible"),
                rs.getInt("kilometrage"),
                rs.getString("carburant")
        );
    }
}