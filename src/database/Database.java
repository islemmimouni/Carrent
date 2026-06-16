package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL      = "jdbc:mysql://localhost:3306/carrental?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "";

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver"); // ← DOIT être ici, dans la méthode
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Connexion MySQL réussie !");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver JAR non trouvé !");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ MySQL non démarré ou base inexistante !");
            e.printStackTrace();
        }
        return connection;
    }
}