import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMySQL {
    private static final String DB_ENGINE = obtenerEnv("DB_ENGINE", "postgres");
    private static final String HOST = obtenerEnv("DB_HOST", "localhost");
    private static final String PUERTO = obtenerEnv("DB_PORT", esPostgres() ? "5432" : "3306");
    private static final String BASE_DATOS = obtenerEnv("DB_NAME", "seguridad_db");
    private static final String USUARIO = obtenerEnv("DB_USER", esPostgres() ? "postgres" : "root");
    private static final String CONTRASENA = obtenerEnv("DB_PASSWORD", "");

    private static boolean esPostgres() {
        return "postgres".equalsIgnoreCase(DB_ENGINE) || "postgresql".equalsIgnoreCase(DB_ENGINE);
    }

    public static String nombreMotor() {
        return esPostgres() ? "PostgreSQL" : "MySQL";
    }

    private static String obtenerEnv(String clave, String valorPorDefecto) {
        String valor = System.getenv(clave);
        return (valor != null && !valor.isBlank()) ? valor : valorPorDefecto;
    }

    public static Connection conectar() throws SQLException {
        String url;
        if (esPostgres()) {
            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("No se encontró el driver org.postgresql.Driver.", e);
            }
            url = String.format("jdbc:postgresql://%s:%s/%s", HOST, PUERTO, BASE_DATOS);
        } else {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("No se encontró el driver mysql-connector-j.", e);
            }
            url = String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                HOST, PUERTO, BASE_DATOS
            );
        }
        return DriverManager.getConnection(url, USUARIO, CONTRASENA);
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("Aviso al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
