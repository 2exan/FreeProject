import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class BaseDatos {

    private static final String PORT = "3307";
    private static final String DB_NAME = "programa";
    private static final String USER = "root";
    private static final String PASSWORD = "mysql";

    private static final String URL = "jdbc:mysql://localhost:" + PORT + "/" + DB_NAME + "?useSSL=false&serverTimezone=UTC";

    public static void guardarPuntuacion(String usuario, int puntos) {
        String sql = "INSERT INTO puntaje (usuario, puntos) VALUES (?, ?)";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("--> [BD] Error: ¡No se encuentra el JAR de MySQL Connector!");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario);
            pstmt.setInt(2, puntos);

            pstmt.executeUpdate();
            System.out.println("--> [BD] ¡Puntuación subida a MySQL Workbench con éxito!");

        } catch (Exception e) {
            System.out.println("--> [BD] Error al conectar con MySQL: " + e.getMessage());
        }
    }
}