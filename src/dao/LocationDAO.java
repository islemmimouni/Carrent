package dao;

import models.Location;
import database.Database;

import java.sql.*;
import java.util.*;

public class LocationDAO {

    public List<Location> findAll() {
        List<Location> list = new ArrayList<>();

        String sql = "SELECT l.id,l.client_id,l.voiture_id,l.date_debut,l.date_fin,l.date_retour,l.prix_total,l.statut," +
                "CONCAT(c.prenom,' ',c.nom) AS client_nom," +
                "CONCAT(v.marque,' ',v.modele,' - ',v.immatriculation) AS voiture_info " +
                "FROM locations l " +
                "JOIN clients c ON l.client_id=c.id " +
                "JOIN voitures v ON l.voiture_id=v.id " +
                "ORDER BY l.id DESC";

        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Location> findByClient(int clientId) {
        List<Location> list = new ArrayList<>();

        String sql = "SELECT l.id,l.client_id,l.voiture_id,l.date_debut,l.date_fin,l.date_retour,l.prix_total,l.statut," +
                "CONCAT(c.prenom,' ',c.nom) AS client_nom," +
                "CONCAT(v.marque,' ',v.modele,' - ',v.immatriculation) AS voiture_info " +
                "FROM locations l " +
                "JOIN clients c ON l.client_id=c.id " +
                "JOIN voitures v ON l.voiture_id=v.id " +
                "WHERE l.client_id=? " +
                "ORDER BY l.id DESC";

        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, clientId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean insert(Location loc) {
        String sql = "INSERT INTO locations (client_id,voiture_id,date_debut,date_fin,prix_total,statut) " +
                "VALUES (?,?,?,?,?,'En cours')";

        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, loc.getClientId());
            ps.setInt(2, loc.getVoitureId());
            ps.setString(3, loc.getDateDebut());
            ps.setString(4, loc.getDateFin());
            ps.setDouble(5, loc.getPrixTotal());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean retourner(int id, String dateRetour) {
        String sql = "UPDATE locations SET date_retour=?, statut='Terminé' WHERE id=?";

        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, dateRetour);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean annuler(int id) {
        try {
            Connection conn = Database.getConnection();

            // récupérer voiture_id
            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT voiture_id FROM locations WHERE id=?"
            );
            ps1.setInt(1, id);
            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                int voitureId = rs.getInt("voiture_id");

                // remettre voiture disponible
                PreparedStatement ps2 = conn.prepareStatement(
                        "UPDATE voitures SET disponible=1 WHERE id=?"
                );
                ps2.setInt(1, voitureId);
                ps2.executeUpdate();
            }

            // annuler location
            PreparedStatement ps3 = conn.prepareStatement(
                    "UPDATE locations SET statut='Annulé' WHERE id=?"
            );
            ps3.setInt(1, id);

            return ps3.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public int countEnCours() {
        String sql = "SELECT COUNT(*) FROM locations WHERE statut='En cours'";

        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public double revenuTotal() {
        String sql = "SELECT COALESCE(SUM(prix_total),0) FROM locations WHERE statut='Terminé'";

        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) return rs.getDouble(1);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // 🔹 mapping ResultSet → Object
    private Location map(ResultSet rs) throws SQLException {
        Location l = new Location(
                rs.getInt("id"),
                rs.getInt("client_id"),
                rs.getInt("voiture_id"),
                rs.getString("date_debut"),
                rs.getString("date_fin"),
                rs.getString("date_retour"),
                rs.getDouble("prix_total"),
                rs.getString("statut")
        );

        l.setClientNom(rs.getString("client_nom"));
        l.setVoitureInfo(rs.getString("voiture_info"));

        return l;
    }
}
