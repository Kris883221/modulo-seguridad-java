import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Interfaz gráfica de escritorio en Java Swing para el Módulo de Seguridad.
 */
public class LoginFrame extends JFrame {
    public static final int MAX_INTENTOS = ModuloSeguridad.MAX_INTENTOS;

    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_SESION = "SESION";

    // Paleta de tema oscuro
    private static final Color BG_WINDOW = new Color(18, 21, 28);
    private static final Color BG_CARD = new Color(28, 33, 44);
    private static final Color BG_INPUT = new Color(15, 23, 42);
    private static final Color BORDER_SUBTLE = new Color(51, 65, 85);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_BLUE_HOVER = new Color(29, 78, 216);
    private static final Color COLOR_SUCCESS = new Color(34, 197, 94);
    private static final Color COLOR_WARNING = new Color(250, 204, 21);
    private static final Color COLOR_ERROR = new Color(248, 113, 113);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;
    private JLabel lblMotorBd;
    private JLabel lblIntentos;
    private JLabel lblEstado;

    private JLabel lblBienvenida;
    private JLabel lblSesionInfo;

    private Connection conexion;
    private int intentosFallidos = 0;
    private boolean bloqueado = false;

    public LoginFrame() {
        super("Módulo de Seguridad - Inicio de Sesión");
        configurarVentana();
        construirInterfaz();
        conectarInicial();
    }

    private void configurarVentana() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(480, 500);
        setMinimumSize(new Dimension(440, 460));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_WINDOW);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarRecursos();
                dispose();
                System.exit(0);
            }
        });
    }

    private void construirInterfaz() {
        mainContainer.setBackground(BG_WINDOW);
        mainContainer.add(crearPanelLogin(), CARD_LOGIN);
        mainContainer.add(crearPanelSesion(), CARD_SESION);

        setLayout(new GridBagLayout());
        add(mainContainer);
        cardLayout.show(mainContainer, CARD_LOGIN);
        getRootPane().setDefaultButton(btnIngresar);
    }

    private JPanel crearPanelLogin() {
        JPanel card = crearTarjetaBase();

        JLabel lblTitulo = new JLabel("Módulo de Seguridad");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(TEXT_PRIMARY);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Autenticación de usuarios");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(TEXT_SECONDARY);
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel infoRow = new JPanel(new BorderLayout(10, 0));
        infoRow.setOpaque(false);
        infoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        lblMotorBd = new JLabel("Motor BD: " + ConexionMySQL.nombreMotor());
        lblMotorBd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMotorBd.setForeground(new Color(96, 165, 250));

        lblIntentos = new JLabel("Intentos restantes: " + MAX_INTENTOS + " / " + MAX_INTENTOS);
        lblIntentos.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblIntentos.setForeground(TEXT_SECONDARY);
        lblIntentos.setHorizontalAlignment(SwingConstants.RIGHT);

        infoRow.add(lblMotorBd, BorderLayout.WEST);
        infoRow.add(lblIntentos, BorderLayout.EAST);

        JLabel lblUsuario = crearEtiquetaCampo("Usuario");
        txtUsuario = new JTextField();
        estilizarCampoTexto(txtUsuario);
        txtUsuario.addActionListener(e -> txtContrasena.requestFocusInWindow());

        JLabel lblContrasena = crearEtiquetaCampo("Contraseña");
        txtContrasena = new JPasswordField();
        estilizarCampoTexto(txtContrasena);

        btnIngresar = new JButton("Ingresar");
        estilizarBotonPrimario(btnIngresar);
        btnIngresar.addActionListener(e -> intentarLogin());

        lblEstado = new JLabel(" ");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEstado.setForeground(TEXT_SECONDARY);
        lblEstado.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSubtitulo);
        card.add(Box.createVerticalStrut(16));
        card.add(infoRow);
        card.add(Box.createVerticalStrut(18));
        card.add(lblUsuario);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUsuario);
        card.add(Box.createVerticalStrut(14));
        card.add(lblContrasena);
        card.add(Box.createVerticalStrut(6));
        card.add(txtContrasena);
        card.add(Box.createVerticalStrut(22));
        card.add(btnIngresar);
        card.add(Box.createVerticalStrut(16));
        card.add(lblEstado);

        return card;
    }

    private JPanel crearPanelSesion() {
        JPanel card = crearTarjetaBase();

        JLabel lblBadge = new JLabel("SESIÓN ACTIVA");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(COLOR_SUCCESS);
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblBienvenida = new JLabel("Bienvenido(a)");
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBienvenida.setForeground(TEXT_PRIMARY);
        lblBienvenida.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblSesionInfo = new JLabel("Acceso concedido correctamente.");
        lblSesionInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSesionInfo.setForeground(TEXT_SECONDARY);
        lblSesionInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnCerrarSesion = new JButton("Cerrar sesión");
        estilizarBotonSecundario(btnCerrarSesion);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        JButton btnSalir = new JButton("Salir");
        estilizarBotonPrimario(btnSalir);
        btnSalir.setMaximumSize(new Dimension(120, 38));
        btnSalir.setPreferredSize(new Dimension(120, 38));
        btnSalir.addActionListener(e -> {
            cerrarRecursos();
            dispose();
            System.exit(0);
        });

        botones.add(btnCerrarSesion);
        botones.add(btnSalir);

        card.add(lblBadge);
        card.add(Box.createVerticalStrut(8));
        card.add(lblBienvenida);
        card.add(Box.createVerticalStrut(8));
        card.add(lblSesionInfo);
        card.add(Box.createVerticalStrut(28));
        card.add(botones);

        return card;
    }

    private JPanel crearTarjetaBase() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setPreferredSize(new Dimension(400, 400));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(28, 28, 28, 28)
        ));
        return card;
    }

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void estilizarCampoTexto(JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setBackground(BG_INPUT);
        campo.setForeground(TEXT_PRIMARY);
        campo.setCaretColor(TEXT_PRIMARY);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        campo.setPreferredSize(new Dimension(340, 38));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private void estilizarBotonPrimario(JButton boton) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setBackground(ACCENT_BLUE);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        boton.setPreferredSize(new Dimension(340, 40));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);

        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(ACCENT_BLUE_HOVER);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(ACCENT_BLUE);
                }
            }
        });
    }

    private void estilizarBotonSecundario(JButton boton) {
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        boton.setBackground(BG_INPUT);
        boton.setForeground(TEXT_PRIMARY);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(130, 38));
    }

    private void conectarInicial() {
        String motor = ConexionMySQL.nombreMotor();
        try {
            conexion = ConexionMySQL.conectar();
            mostrarEstado("Conectado a " + motor + ". Ingresa tus credenciales.", COLOR_SUCCESS);
        } catch (SQLException e) {
            mostrarEstado("<html>No se pudo conectar a " + motor + ": " + escaparHtml(e.getMessage()) + "</html>",
                    COLOR_ERROR);
        }
    }

    private boolean asegurarConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conexion = ConexionMySQL.conectar();
            }
            return true;
        } catch (SQLException e) {
            mostrarEstado("<html>Error de conexión (" + ConexionMySQL.nombreMotor() + "): "
                    + escaparHtml(e.getMessage()) + "</html>", COLOR_ERROR);
            return false;
        }
    }

    private void intentarLogin() {
        if (bloqueado) {
            return;
        }

        String usuario = txtUsuario.getText().trim();
        char[] passwordChars = txtContrasena.getPassword();
        String contrasena = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            mostrarEstado("Ingresa usuario y contraseña.", COLOR_WARNING);
            return;
        }

        if (!asegurarConexion()) {
            return;
        }

        try {
            String nombreCompleto = validarCredenciales(conexion, usuario, contrasena);
            if (nombreCompleto != null) {
                intentosFallidos = 0;
                actualizarContadorIntentos();
                mostrarEstado("Acceso concedido.", COLOR_SUCCESS);
                abrirPanelSesion(nombreCompleto, usuario);
            } else {
                manejarFalloAutenticacion();
            }
        } catch (SQLException e) {
            mostrarEstado("<html>Error SQL al validar: " + escaparHtml(e.getMessage()) + "</html>", COLOR_ERROR);
        }
    }

    private String validarCredenciales(Connection conn, String usuario, String contrasena) throws SQLException {
        String sql = "SELECT nombre_completo FROM usuarios WHERE usuario = ? AND contrasena = ? AND activo = 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario);
            stmt.setString(2, contrasena);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nombre_completo");
                }
            }
        }
        return null;
    }

    private void manejarFalloAutenticacion() {
        intentosFallidos++;
        int restantes = MAX_INTENTOS - intentosFallidos;
        actualizarContadorIntentos();
        txtContrasena.setText("");

        if (restantes > 0) {
            mostrarEstado("Credenciales incorrectas. Te quedan " + restantes + " intento(s).", COLOR_ERROR);
            txtContrasena.requestFocusInWindow();
        } else {
            bloquearPorExcesoIntentos();
        }
    }

    private void actualizarContadorIntentos() {
        int restantes = Math.max(0, MAX_INTENTOS - intentosFallidos);
        lblIntentos.setText("Intentos restantes: " + restantes + " / " + MAX_INTENTOS);
        if (restantes == 0) {
            lblIntentos.setForeground(COLOR_ERROR);
        } else if (restantes <= 2) {
            lblIntentos.setForeground(COLOR_WARNING);
        } else {
            lblIntentos.setForeground(TEXT_SECONDARY);
        }
    }

    private void bloquearPorExcesoIntentos() {
        bloqueado = true;
        txtUsuario.setEnabled(false);
        txtContrasena.setEnabled(false);
        btnIngresar.setEnabled(false);
        btnIngresar.setBackground(BORDER_SUBTLE);
        mostrarEstado("<html>[BLOQUEO DE SEGURIDAD] Superaste el límite de " + MAX_INTENTOS
                + " intentos fallidos. La aplicación se cerrará...</html>", COLOR_ERROR);

        Timer timer = new Timer(2000, e -> {
            cerrarRecursos();
            dispose();
            System.exit(1);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void abrirPanelSesion(String nombreCompleto, String usuario) {
        lblBienvenida.setText("Bienvenido(a), " + nombreCompleto);
        lblSesionInfo.setText("<html>Usuario: <b>" + escaparHtml(usuario)
                + "</b><br>Motor BD activo: <b>" + escaparHtml(ConexionMySQL.nombreMotor()) + "</b></html>");
        cardLayout.show(mainContainer, CARD_SESION);
    }

    private void cerrarSesion() {
        intentosFallidos = 0;
        actualizarContadorIntentos();
        txtUsuario.setText("");
        txtContrasena.setText("");
        mostrarEstado("Sesión cerrada. Ingresa tus credenciales.", TEXT_SECONDARY);
        cardLayout.show(mainContainer, CARD_LOGIN);
        txtUsuario.requestFocusInWindow();
    }

    private void mostrarEstado(String mensaje, Color color) {
        lblEstado.setText(mensaje);
        lblEstado.setForeground(color);
    }

    private void cerrarRecursos() {
        ConexionMySQL.cerrar(conexion);
        conexion = null;
    }

    private String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
