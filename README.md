# Módulo de Seguridad Java (PostgreSQL 17 / MySQL)

Módulo de autenticación por consola en Java 17 con JDBC (`PreparedStatement`), conteo de intentos restantes y bloqueo automático (`System.exit(1)`) tras 5 intentos fallidos consecutivos.

## Requisitos
- **JDK 17**
- **PostgreSQL 17** (motor por defecto) o **MySQL 8**
- Driver JDBC en `lib/`:
  - PostgreSQL: `lib/postgresql-42.7.4.jar`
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
4. Para ejecutar: abrir la vista **Run and Debug** (`Ctrl+Shift+D`), seleccionar **Ejecutar ModuloSeguridad (PostgreSQL 17)** (o **MySQL**) y presionar `F5`.

## Compilación y ejecución desde terminal (PowerShell)
```powershell
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
$env:DB_ENGINE="postgres"
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="seguridad_db"
$env:DB_USER="postgres"
$env:DB_PASSWORD="TU_PASSWORD"
java -Dfile.encoding=UTF-8 -cp "out;lib/*" ModuloSeguridad
```
