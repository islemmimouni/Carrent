package dao;

import models.Admin;
import database.Database;
import java.sql.*;

public class AdminDAO {

    public Admin authenticate(String username, String password) {
        try {
            //connecter a la base de donnees
            Connection conn = Database.getConnection();
            //Exécution des requêtes SQL
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM admins WHERE (username=? OR email=?) AND mot_de_passe=?"
            );
            ps.setString(1, username);
            ps.setString(2, username);
            ps.setString(3, password);
            //Récupération des résultats
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Admin(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("mot_de_passe"),
                        rs.getString("nom"),
                        rs.getString("email")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}