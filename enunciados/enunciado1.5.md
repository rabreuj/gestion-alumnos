# Sistema de gestión de alumnos — Versión 1.5

## Introducción a JDBC y preparación de la migración

### 1. Objetivo

En las versiones anteriores hemos utilizado archivos de texto como mecanismo principal de persistencia de nuestra aplicación.

A partir de esta versión comenzaremos a migrar el sistema de almacenamiento a una base de datos PostgreSQL, utilizando JDBC para establecer la comunicación entre Java y la base de datos.

En esta primera etapa prepararemos el entorno y comprobaremos que nuestra aplicación puede conectarse correctamente a PostgreSQL.

Las funcionalidades de la versión 1.4 deberán seguir funcionando sin modificaciones.

### 2. Creación de una rama de desarrollo

Antes de comenzar, comprueba que todos los cambios de la versión 1.4 están guardados en el repositorio.

Crea una nueva rama denominada `migracion-jdbc`:

```bash
git switch -c migracion-jdbc
```

Publica la rama en GitHub:

```bash
git push -u origin migracion-jdbc
```

A partir de este momento, todos los cambios relacionados con la migración a JDBC se realizarán en esta rama.

No se deberá fusionar con `main` hasta que la migración esté completa.

### 3. Preparación de PostgreSQL

Crea un archivo `compose.yaml` en la raíz del proyecto con el siguiente contenido:

```yaml
services:
  postgres:
    image: postgres:17
    environment:
      POSTGRES_DB: gestion_alumnos
      POSTGRES_USER: dam
      POSTGRES_PASSWORD: dam123
    ports:
      - "127.0.0.1:5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

Levanta el contenedor mediante:

```bash
docker compose up -d
```

Comprueba que se encuentra en ejecución:

```bash
docker compose ps
```

### 4. Conexión mediante DBeaver

Crea una nueva conexión PostgreSQL en DBeaver utilizando los siguientes datos:

| Parámetro | Valor |
|---|---|
| Host | localhost |
| Puerto | 5432 |
| Base de datos | gestion_alumnos |
| Usuario | dam |
| Contraseña | dam123 |

Comprueba que puedes establecer la conexión correctamente.

### 5. Creación de la tabla de alumnos

Ejecuta la siguiente sentencia SQL desde DBeaver:

```sql
CREATE TABLE alumnos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    edad INTEGER NOT NULL,
    ciclo VARCHAR(50) NOT NULL
);
```

Comprueba que la tabla se ha creado correctamente.

Aunque la tabla incorpora un identificador único para cada alumno, todavía no será necesario modificar la clase `Alumno`.

Guarda la sentencia SQL en un archivo `sql/init.sql` dentro del proyecto.

### 6. Incorporación del driver JDBC

Añade la siguiente dependencia al archivo `pom.xml`, conservando las dependencias existentes:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.5</version>
</dependency>
```

Actualiza la versión del proyecto a `1.5.0`.

Comprueba que Maven descarga correctamente la dependencia y que el proyecto sigue compilando.

### 7. Centralización de la conexión

Crea un nuevo paquete denominado `config` y, dentro de él, una clase llamada `DatabaseConfig`.

Esta clase será responsable de centralizar los datos de conexión a PostgreSQL y proporcionar conexiones al resto de la aplicación.

Deberá contener:

- Una constante con la URL de conexión.
- Una constante con el usuario.
- Una constante con la contraseña.
- Un método público y estático llamado `getConnection()`.

La URL de conexión será:

```text
jdbc:postgresql://localhost:5432/gestion_alumnos
```

El método deberá tener la siguiente firma:

```java
public static Connection getConnection()
        throws SQLException
```

Utiliza `DriverManager.getConnection()` para obtener y devolver la conexión.

La clase no deberá solicitar información al usuario ni mostrar mensajes por consola.

### 8. Comprobación de la conexión

Crea una clase llamada `TestConexion` con un método `main` independiente del programa principal.

Desde esta clase:

1. Obtén una conexión utilizando `DatabaseConfig.getConnection()`.
2. Utiliza `try-with-resources` para garantizar el cierre de la conexión.
3. Comprueba que la conexión es válida mediante el método `isValid()`.
4. Muestra un mensaje indicando el resultado.
5. Gestiona las posibles excepciones de tipo `SQLException`.

Ejecuta la clase con PostgreSQL en funcionamiento y comprueba el resultado.

Detén el contenedor mediante:

```bash
docker compose stop
```

Vuelve a ejecutar la clase y comprueba cómo se gestiona el error de conexión.

Finalmente, vuelve a iniciar PostgreSQL:

```bash
docker compose up -d
```

### 9. Estructura del proyecto

Al finalizar esta versión, el proyecto deberá presentar la siguiente estructura:

```text
gestion-alumnos/
├── compose.yaml
├── pom.xml
├── .gitignore
├── sql/
│   └── init.sql
├── datos/
└── src/main/java/com/cesur/gestionalumnos/
    ├── Main.java
    ├── TestConexion.java
    ├── config/
    │   └── DatabaseConfig.java
    ├── model/
    │   └── Alumno.java
    ├── service/
    │   └── AlumnoService.java
    └── repository/
        ├── AlumnoRepository.java
        └── AlumnoJsonRepository.java
```

### 10. Comprobaciones finales

Antes de finalizar la práctica, comprueba que:

- PostgreSQL funciona mediante Docker Compose.
- Puedes acceder a la base de datos desde DBeaver.
- La tabla `alumnos` existe.
- El driver JDBC está correctamente configurado.
- La clase `DatabaseConfig` permite obtener conexiones.
- La clase `TestConexion` funciona correctamente.
- Los errores de conexión se gestionan adecuadamente.
- Todas las funcionalidades de la versión 1.4 siguen funcionando.
- El proyecto compila correctamente mediante Maven.

### 11. Restricciones

En esta versión no se deberá:

- Modificar la clase `Alumno`.
- Modificar los repositorios existentes.
- Modificar el servicio ni el menú principal.
- Implementar operaciones CRUD mediante JDBC.
- Eliminar la persistencia mediante archivos TXT o JSON.
- Fusionar la rama `migracion-jdbc` con `main`.

### 12. Finalización

Guarda los cambios realizados mediante Git:

```bash
git add .
git commit -m "Version 1.5: preparacion de PostgreSQL y JDBC"
git push
```

La rama `main` deberá conservar la versión 1.4, mientras que la rama `migracion-jdbc` contendrá los cambios correspondientes a la versión 1.5.