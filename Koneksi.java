package gymfitness;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Koneksi ke database MySQL (Laragon).
 * Kalau password root kamu tidak kosong, ubah nilai PASS di bawah.
 */
public class Koneksi {

    private static final String URL =
        "jdbc:mysql://localhost:3306/gymfitness_9?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
