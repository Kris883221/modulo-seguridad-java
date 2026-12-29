# Módulo de Seguridad Java (PostgreSQL 17 / MySQL)

Módulo de autenticación en Java 25 con interfaz gráfica de escritorio (**Java Swing**) y modo consola (`--cli`) usando JDBC (`PreparedStatement`), conteo de intentos restantes y bloqueo automático (`System.exit(1)`) tras 5 intentos fallidos consecutivos.

## Requisitos
- **JDK 25 LTS**
- **PostgreSQL 17** (motor por defecto) o **MySQL 8**
- Driver JDBC en `lib/`:
  - PostgreSQL: `lib/postgresql-42.7.12.jar`
  - MySQL (opcional): `mysql-connector-j-8.4.0.jar`
- **Visual Studio Code** con *Extension Pack for Java* (para usar `.vscode/launch.json` y `.vscode/tasks.json`)

## Configuración de Base de Datos

### Opción A: PostgreSQL 17 (por defecto)
1. Crear la base de datos `seguridad_db` y cargar el esquema y los usuarios de prueba:
   ```powershell
   psql -U postgres -c "CREATE DATABASE seguridad_db;"
   psql -U postgres -d seguridad_db -f database_pg.sql
   ```

### Opción B: MySQL
1. Colocar `mysql-connector-j-8.4.0.jar` dentro de `lib/` (o compilar/ejecutar con Maven usando `pom.xml`).
2. Ejecutar el script [database.sql](database.sql):
   ```powershell
   mysql -u root -p < database.sql
   ```

### Usuarios de prueba
| Usuario | Contraseña | Nombre completo |
| :--- | :--- | :--- |
| `admin` | `Admin1234!` | Administrador del Sistema |
| `juan.perez` | `Clave2026*` | Juan Pérez |
| `maria.lopez` | `Segura99#` | María López |

## Ejecución en Visual Studio Code
1. Abrir la carpeta `modulo-seguridad-java` en VS Code.
2. Editar `.vscode/launch.json` y colocar tu contraseña en `DB_PASSWORD` (y ajustar `DB_USER`, `DB_HOST`, `DB_PORT` o `DB_NAME` si es necesario).
3. Para compilar manualmente: **Terminal → Run Build Task...** (`Ctrl+Shift+B`), que ejecuta `Compilar ModuloSeguridad`.
4. Abrir la vista **Run and Debug** (`Ctrl+Shift+D`):
   - **Interfaz gráfica (Swing)**: seleccionar **ModuloSeguridad (GUI Swing)** y presionar `F5` (o `Ctrl+F5`).
   - **Modo consola (CLI)**: seleccionar **Ejecutar ModuloSeguridad (PostgreSQL 17)** o **Ejecutar ModuloSeguridad (MySQL)** y presionar `F5`.

### Cómo probar la interfaz gráfica (GUI Swing)
1. Al iniciar **ModuloSeguridad (GUI Swing)** se abrirá la ventana `LoginFrame` con tema oscuro, mostrando el motor de BD activo (`PostgreSQL` o `MySQL`) y el contador `Intentos restantes: 5 / 5`.
2. **Prueba de login válido**: ingresa `admin` / `Admin1234!` (u otro usuario de prueba) y haz clic en **Ingresar** (o presiona `Enter`). Verás el panel de **Sesión activa** con tu nombre completo, sin cerrarse de golpe, con opciones para **Cerrar sesión** o **Salir**.
3. **Prueba de bloqueo por 5 fallos**: ingresa credenciales incorrectas 5 veces consecutivas. En cada fallo disminuirá el contador de intentos restantes; al 5.º fallo el formulario se bloqueará, mostrará el aviso de seguridad y cerrará la aplicación automáticamente (`System.exit(1)`).

## Compilación y ejecución desde terminal (PowerShell)
```powershell
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
$env:DB_ENGINE="postgres"
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="seguridad_db"
$env:DB_USER="postgres"
$env:DB_PASSWORD="TU_PASSWORD"
# Lanzar interfaz gráfica (por defecto o con --gui)
java -Dfile.encoding=UTF-8 -cp "out;lib/*" ModuloSeguridad
# Lanzar modo consola
java -Dfile.encoding=UTF-8 -cp "out;lib/*" ModuloSeguridad --cli
```
