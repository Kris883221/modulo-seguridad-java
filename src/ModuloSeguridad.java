import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import javax.swing.SwingUtilities;

public class ModuloSeguridad {
    public static final int MAX_INTENTOS = 5;

    public static String validarCredenciales(Connection conexion, String usuario, String contrasena)
            throws SQLException {
        String sql = "SELECT nombre_completo FROM usuarios WHERE usuario = ? AND contrasena = ? AND activo = 1";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, usuario);
            stmt.setString(2, contrasena);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("nombre_completo");
            }
        }
        return null;
    }

    public static void main(String[] args) {
        if (args.length == 0 || "--gui".equalsIgnoreCase(args[0])) {
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            return;
        }

        if ("--cli".equalsIgnoreCase(args[0])) {
            ejecutarModoConsola();
            return;
        }

        System.err.println("Argumento no reconocido: " + args[0]);
        System.err.println("Uso: java ModuloSeguridad [--gui | --cli]");
        System.exit(1);
    }

    private static void ejecutarModoConsola() {
        System.out.println("=== MÓDULO DE SEGURIDAD - INICIO DE SESIÓN ===");
        String motor = ConexionMySQL.nombreMotor();
        Connection conexion = null;
        try {
            conexion = ConexionMySQL.conectar();
            System.out.println("[OK] Conexión establecida con " + motor + ".\n");
        } catch (SQLException e) {
            System.err.println("[ERROR] No se pudo conectar a " + motor + ": " + e.getMessage());
            System.exit(2);
            return;
        }

        int intentosFallidos = 0;
        boolean autenticado = false;

        try (Scanner scanner = new Scanner(System.in)) {
            while (intentosFallidos < MAX_INTENTOS) {
                System.out.print("Usuario: ");
                if (!scanner.hasNextLine()) break;
                String usuario = scanner.nextLine().trim();

                System.out.print("Contraseña: ");
                if (!scanner.hasNextLine()) break;
                String contrasena = scanner.nextLine();

                try {
                    String nombreCompleto = validarCredenciales(conexion, usuario, contrasena);
                    if (nombreCompleto != null) {
                        System.out.println("\n[ACCESO CONCEDIDO] Bienvenido(a), " + nombreCompleto + ".");
                        autenticado = true;
                        break;
                    } else {
                        intentosFallidos++;
                        int restantes = MAX_INTENTOS - intentosFallidos;
                        System.out.println("[ERROR] Credenciales incorrectas. Intento "
                                + intentosFallidos + " de " + MAX_INTENTOS + ".");
                        if (restantes > 0) {
                            System.out.println("Intentos restantes: " + restantes + "\n");
                        }
                    }
                } catch (SQLException e) {
                    System.err.println("[ERROR SQL] No se pudo validar el usuario: " + e.getMessage());
                    break;
                }
            }
        } finally {
            ConexionMySQL.cerrar(conexion);
        }

        if (!autenticado && intentosFallidos >= MAX_INTENTOS) {
            System.out.println("\n[BLOQUEO DE SEGURIDAD] Has superado el límite de " + MAX_INTENTOS
                    + " intentos fallidos consecutivos.");
            System.out.println("El programa se cerrará automáticamente.");
            System.exit(1);
        }
    }
}
