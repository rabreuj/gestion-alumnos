# Sistema de gestión de alumnos (versión 1.3)

## Objetivos

En las versiones anteriores desarrollamos una aplicación para gestionar alumnos, utilizando archivos de texto para almacenar la información y organizando el código en tres capas.

En la versión 1.2 migramos nuestro proyecto a Maven y organizamos las clases mediante paquetes.

En esta nueva versión vamos a incorporar dos funcionalidades:

- Exportar los alumnos almacenados a un archivo JSON.
- Importar alumnos desde un archivo JSON, permitiendo añadirlos a los existentes o reemplazarlos completamente.

Para ello, utilizaremos la biblioteca Jackson, que incorporaremos al proyecto mediante Maven.

Además, aprenderemos a trabajar con varios repositorios desde una misma capa de negocio y a reutilizar código desarrollado en versiones anteriores.

**El archivo `alumnos.txt` seguirá siendo nuestro sistema principal de almacenamiento.** Utilizaremos JSON como formato de intercambio de información.

---

## 1. Incorporar Jackson al proyecto

Continuaremos trabajando sobre el proyecto Maven desarrollado en la versión 1.2.

### Requisitos

1. Abrir el archivo `pom.xml`.
2. Actualizar la versión de nuestro proyecto a `1.3.0`.
3. Añadir la dependencia de Jackson.
4. Recargar el proyecto Maven.
5. Comprobar que podemos importar las clases de Jackson.

### Dependencia

Dentro de la sección `dependencies` del archivo `pom.xml`, añade:

```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.18.2</version>
</dependency>
```

Si todavía no existe la sección `dependencies`, deberás crearla.

### Comprobación

Comprueba que puedes utilizar el siguiente import:

```java
import com.fasterxml.jackson.databind.ObjectMapper;
```

Si el IDE no reconoce la biblioteca, comprueba que la dependencia está correctamente declarada y recarga el proyecto Maven.

---

## 2. Organización de la aplicación

Mantendremos nuestra arquitectura de tres capas, pero incorporaremos una nueva clase a la capa de datos.

| Capa | Clase | Responsabilidad |
|---|---|---|
| Presentación | `Main` | Interactuar con el usuario |
| Negocio | `AlumnoService` | Coordinar las operaciones sobre alumnos |
| Datos | `AlumnoRepository` | Leer y escribir archivos TXT |
| Datos | `AlumnoJsonRepository` | Leer y escribir archivos JSON |
| Modelo | `Alumno` | Representar los datos de un alumno |

### Estructura del proyecto

```text
gestion-alumnos/
├── pom.xml
├── .gitignore
├── datos/
│   └── alumnos.txt
└── src/
    └── main/
        └── java/
            └── com/
                └── cesur/
                    └── gestionalumnos/
                        ├── Main.java
                        ├── model/
                        │   └── Alumno.java
                        ├── service/
                        │   └── AlumnoService.java
                        └── repository/
                            ├── AlumnoRepository.java
                            └── AlumnoJsonRepository.java
```

### Comunicación entre capas

```text
                 USUARIO
                    |
                    v
                   Main
                    |
                    v
              AlumnoService
                /       \
               v         v
   AlumnoRepository   AlumnoJsonRepository
           |                   |
           v                   v
      alumnos.txt         alumnos.json
```

**Reglas importantes:**

- `Main` no debe leer ni escribir archivos directamente.
- `AlumnoService` debe coordinar las operaciones de ambos repositorios.
- `AlumnoRepository` no debe utilizar Jackson.
- `AlumnoJsonRepository` no debe conocer la existencia de `AlumnoRepository`.
- Solamente `AlumnoJsonRepository` utilizará Jackson.

---

## 3. Adaptar la clase Alumno

Para que Jackson pueda reconstruir fácilmente nuestros objetos `Alumno` a partir de un archivo JSON, vamos a adaptar ligeramente nuestra clase.

### Requisitos

1. Mantener los atributos existentes.
2. Mantener el constructor que recibe todos los atributos.
3. Añadir un constructor vacío.
4. Mantener los getters.
5. Añadir los setters correspondientes.
6. Mantener el método `toString()`.

### Pistas

Constructor vacío:

```java
public Alumno() {
}
```

Ejemplo de setter:

```java
public void setNombre(String nombre) {
    this.nombre = nombre;
}
```

Completa los setters de los demás atributos.

**Importante:** no debemos eliminar el constructor que utilizábamos en las versiones anteriores.

La clase `Alumno` seguirá sin acceder a archivos ni solicitar información al usuario.

---

## 4. Crear AlumnoJsonRepository

Esta clase será responsable de leer y escribir archivos JSON utilizando Jackson.

Trabajará siempre con objetos `Alumno` y listas de alumnos.

### Estructura inicial

```java
package com.cesur.gestionalumnos.repository;

import com.cesur.gestionalumnos.model.Alumno;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

public class AlumnoJsonRepository {

    private ObjectMapper mapper;

    public AlumnoJsonRepository() {
        this.mapper = new ObjectMapper();
    }

    public ArrayList<Alumno> leer(Path ruta)
            throws IOException {

        // Pendiente
        return new ArrayList<>();
    }

    public void escribir(Path ruta, ArrayList<Alumno> alumnos)
            throws IOException {

        // Pendiente
    }
}
```

A diferencia de `AlumnoRepository`, esta clase no tendrá una ruta fija. Recibirá la ruta del archivo JSON como parámetro en cada operación.

### Parte A — Implementar leer()

El método deberá leer un archivo JSON que contiene un array de alumnos y devolver un `ArrayList<Alumno>`.

**Requisitos:**

1. Recibir la ruta del archivo mediante un parámetro de tipo `Path`.
2. Utilizar el método `readValue()` de `ObjectMapper`.
3. Convertir el contenido del archivo en un `ArrayList<Alumno>`.
4. Devolver la lista obtenida.

**Pistas:**

Para convertir un `Path` en un `File`, podemos utilizar:

```java
ruta.toFile()
```

Para indicar a Jackson el tipo de colección que queremos obtener, utilizaremos:

```java
new TypeReference<ArrayList<Alumno>>() {}
```

Recuerda que Jackson necesita conocer tanto el tipo de colección como el tipo de los objetos que contiene.

No es necesario recorrer manualmente el JSON mediante `JsonNode`.

### Parte B — Implementar escribir()

El método recibirá una ruta y una lista de alumnos. Deberá convertir los objetos en JSON y guardar el resultado en el archivo indicado.

**Requisitos:**

1. Recibir la ruta del archivo.
2. Recibir el `ArrayList<Alumno>` que queremos exportar.
3. Utilizar Jackson para serializar la lista.
4. Escribir el resultado en el archivo.
5. Utilizar un formato JSON legible.

**Pista:**

Jackson permite generar JSON con indentación mediante:

```java
mapper.writerWithDefaultPrettyPrinter()
```

El objeto obtenido dispone del método `writeValue()`, al que podemos pasar el archivo y la lista que queremos guardar.

### Resultado esperado

Si exportamos una lista de tres alumnos, el archivo deberá tener un contenido similar al siguiente:

```json
[
  {
    "nombre": "Ana",
    "edad": 20,
    "ciclo": "DAM"
  },
  {
    "nombre": "Pedro",
    "edad": 22,
    "ciclo": "DAW"
  },
  {
    "nombre": "Lucia",
    "edad": 19,
    "ciclo": "DAM"
  }
]
```

**Importante:** no debemos construir el JSON manualmente mediante concatenaciones de cadenas. Jackson se encargará de realizar la conversión.

---

## 5. Ampliar AlumnoRepository

Nuestro repositorio TXT ya permite guardar alumnos individualmente, recuperar todos los alumnos y realizar las operaciones necesarias para eliminar alumnos por nombre.

Ahora necesitamos asegurarnos de que también permite realizar dos operaciones sobre listas completas:

| Método | Responsabilidad |
|---|---|
| `guardarTodos()` | Añadir varios alumnos a los existentes |
| `sobrescribirTodos()` | Reemplazar todos los alumnos almacenados |

### Parte A — Implementar guardarTodos()

El método recibirá una lista de alumnos y añadirá todos sus elementos al archivo TXT, conservando los registros anteriores.

```java
public void guardarTodos(ArrayList<Alumno> alumnos)
        throws IOException {

    // Pendiente
}
```

**Requisitos:**

1. Recibir un `ArrayList<Alumno>`.
2. Recorrer la lista mediante un `for-each`.
3. Reutilizar el método `guardar()` para almacenar cada alumno.
4. Conservar los alumnos que ya estaban almacenados.

**Pista:**

Ya disponemos de un método que permite guardar un alumno individualmente:

```java
guardar(alumno);
```

No es necesario volver a implementar la escritura del archivo.

### Ejemplo

Contenido inicial de `alumnos.txt`:

```text
Ana;20;DAM
Pedro;22;DAW
```

Si llamamos a `guardarTodos()` con una lista que contiene dos alumnos nuevos, el resultado deberá ser:

```text
Ana;20;DAM
Pedro;22;DAW
Lucia;19;DAM
Carlos;25;ASIR
```

### Parte B — Implementar o reutilizar sobrescribirTodos()

El método recibirá una lista de alumnos y reemplazará completamente el contenido del archivo TXT.

```java
public void sobrescribirTodos(ArrayList<Alumno> alumnos)
        throws IOException {

    // Pendiente
}
```

**Reutilización del código de la versión 1.1**

En la versión 1.1, al implementar la eliminación de alumnos por nombre, ya trabajamos con la lógica necesaria para sobrescribir el archivo TXT con los alumnos restantes.

Dependiendo de cómo hayas implementado aquella funcionalidad:

- Si ya dispones de un método `sobrescribirTodos()`, puedes reutilizarlo directamente.
- Si dispones de un método equivalente con otro nombre, puedes adaptarlo.
- Si la lógica de sobrescritura se encuentra dentro del método de eliminación, deberás extraerla a un método independiente.
- Adapta la operación de eliminación por nombre para que reutilice `sobrescribirTodos()`.

**No debemos duplicar la lógica de escritura del archivo.**

En caso de que necesites implementar o adaptar el método, recuerda los siguientes pasos:

1. Recibir un `ArrayList<Alumno>`.
2. Abrir el archivo mediante `Files.newBufferedWriter()`.
3. Utilizar `StandardOpenOption.CREATE`.
4. Utilizar `StandardOpenOption.TRUNCATE_EXISTING`.
5. Recorrer la lista de alumnos.
6. Convertir cada alumno al formato `Nombre;Edad;Ciclo`.
7. Escribir cada registro en una línea.
8. Utilizar `try-with-resources`.

### Ejemplo

Contenido inicial de `alumnos.txt`:

```text
Ana;20;DAM
Pedro;22;DAW
```

Si llamamos a `sobrescribirTodos()` con una lista que contiene dos alumnos diferentes, el resultado deberá ser:

```text
Lucia;19;DAM
Carlos;25;ASIR
```

Los registros anteriores ya no deberán aparecer.

### Diferencia entre ambas operaciones

```text
guardarTodos()
    Alumnos existentes + Alumnos nuevos

sobrescribirTodos()
    Solamente los alumnos nuevos
```

---

## 6. Ampliar AlumnoService

Hasta ahora, nuestro servicio utilizaba un único repositorio.

A partir de esta versión, deberá utilizar ambos repositorios para coordinar las operaciones de importación y exportación.

### Parte A — Adaptar el constructor

Añade un nuevo atributo de tipo `AlumnoJsonRepository` y modifica el constructor para recibir ambos repositorios.

```java
private AlumnoRepository repository;
private AlumnoJsonRepository jsonRepository;

public AlumnoService(
        AlumnoRepository repository,
        AlumnoJsonRepository jsonRepository) {

    this.repository = repository;
    this.jsonRepository = jsonRepository;
}
```

Mantén todos los métodos desarrollados en las versiones anteriores.

### Parte B — Implementar exportarAlumnos()

Este método deberá recuperar todos los alumnos almacenados en el TXT y exportarlos a un archivo JSON.

```java
public void exportarAlumnos(Path ruta)
        throws IOException {

    // Pendiente
}
```

**Requisitos:**

1. Recuperar todos los alumnos utilizando `repository.obtenerTodos()`.
2. Guardar el resultado en un `ArrayList<Alumno>`.
3. Llamar al método `escribir()` de `jsonRepository`.
4. Pasar la ruta y la lista obtenida como parámetros.

**Pista:**

La lógica necesaria para recuperar todos los alumnos ya está implementada desde las primeras versiones de nuestra aplicación.

No necesitamos volver a leer manualmente el archivo TXT.

### Flujo de la exportación

```text
alumnos.txt
     |
     v
AlumnoRepository
     |
     v
ArrayList<Alumno>
     |
     v
AlumnoService
     |
     v
AlumnoJsonRepository
     |
     v
alumnos.json
```

### Parte C — Implementar importarAlumnos()

Este método deberá recuperar los alumnos de un archivo JSON y añadirlos a los alumnos existentes.

```java
public void importarAlumnos(Path ruta)
        throws IOException {

    // Pendiente
}
```

**Requisitos:**

1. Llamar al método `leer()` de `jsonRepository`.
2. Recibir el `ArrayList<Alumno>` obtenido.
3. Llamar al método `guardarTodos()` de `repository`.
4. Pasar la lista obtenida como parámetro.

Los alumnos que ya estaban almacenados deberán conservarse.

### Parte D — Implementar importarYReemplazarAlumnos()

Este método deberá recuperar los alumnos de un archivo JSON y reemplazar completamente los alumnos existentes.

```java
public void importarYReemplazarAlumnos(Path ruta)
        throws IOException {

    // Pendiente
}
```

**Requisitos:**

1. Llamar al método `leer()` de `jsonRepository`.
2. Recibir el `ArrayList<Alumno>` obtenido.
3. Llamar al método `sobrescribirTodos()` de `repository`.
4. Pasar la lista obtenida como parámetro.

### Flujo de la importación

```text
alumnos.json
     |
     v
AlumnoJsonRepository
     |
     v
ArrayList<Alumno>
     |
     v
AlumnoService
     |
     v
AlumnoRepository
     |
     v
alumnos.txt
```

**Importante:** debemos leer completamente el archivo JSON antes de modificar el archivo TXT. De esta manera, si se produce un error durante la lectura del JSON, los alumnos existentes no se modificarán.

`AlumnoService` no debe utilizar directamente `ObjectMapper`, `BufferedReader` ni `BufferedWriter`.

---

## 7. Ampliar la capa de presentación — Main

Vamos a incorporar las nuevas funcionalidades al menú de nuestra aplicación.

### Parte A — Crear los repositorios

Adapta la inicialización de los objetos en el método `main()`:

```java
Path ruta = Path.of("datos", "alumnos.txt");

AlumnoRepository repository =
        new AlumnoRepository(ruta);

AlumnoJsonRepository jsonRepository =
        new AlumnoJsonRepository();

AlumnoService service =
        new AlumnoService(repository, jsonRepository);
```

A partir de este momento, el servicio podrá utilizar ambos repositorios.

### Parte B — Ampliar el menú

Mantén las funcionalidades de las versiones anteriores y añade las opciones de importación y exportación.

El menú deberá tener una estructura similar a la siguiente:

```text
===== GESTION DE ALUMNOS =====

1. Registrar alumno
2. Mostrar alumnos
3. Eliminar alumno por nombre
4. Exportar alumnos a JSON
5. Importar alumnos desde JSON
6. Salir

Selecciona una opcion:
```

Adapta el `switch` y la condición de salida del bucle.

### Parte C — Exportar alumnos a JSON

Cuando el usuario seleccione esta opción, el programa deberá:

1. Solicitar la ruta del archivo JSON de destino.
2. Leer la ruta mediante `Scanner`.
3. Convertir la cadena introducida en un objeto `Path`.
4. Llamar a `service.exportarAlumnos()`.
5. Mostrar un mensaje de confirmación si la operación se realiza correctamente.
6. Capturar las posibles excepciones.

**Pista:**

```java
String nombreArchivo = scanner.nextLine();

Path rutaJson = Path.of(nombreArchivo);
```

Para simplificar el ejercicio, utilizaremos rutas dentro del directorio `datos`, que deberá existir previamente.

### Ejemplo de ejecución

```text
Selecciona una opcion: 4

Introduce la ruta del archivo JSON:
datos/exportacion.json

Alumnos exportados correctamente.
```

Si el archivo JSON ya existe, su contenido será reemplazado por la nueva exportación.

### Parte D — Importar alumnos desde JSON

Cuando el usuario seleccione esta opción, deberá aparecer un segundo menú:

```text
===== IMPORTAR ALUMNOS =====

1. Añadir alumnos a los existentes
2. Reemplazar todos los alumnos
3. Cancelar

Selecciona una opcion:
```

#### Opción 1 — Añadir alumnos

1. Solicitar la ruta del archivo JSON.
2. Convertir la ruta en un objeto `Path`.
3. Llamar a `service.importarAlumnos()`.
4. Mostrar un mensaje de confirmación.

#### Opción 2 — Reemplazar alumnos

1. Solicitar la ruta del archivo JSON.
2. Advertir al usuario de que se eliminarán los alumnos almacenados actualmente.
3. Solicitar confirmación.
4. Si el usuario confirma, llamar a `service.importarYReemplazarAlumnos()`.
5. Mostrar un mensaje de confirmación.
6. Si el usuario no confirma, cancelar la operación.

#### Opción 3 — Cancelar

Volver al menú principal sin modificar los datos.

### Ejemplo de ejecución

```text
Selecciona una opcion: 5

===== IMPORTAR ALUMNOS =====

1. Añadir alumnos a los existentes
2. Reemplazar todos los alumnos
3. Cancelar

Selecciona una opcion: 2

Introduce la ruta del archivo JSON:
datos/importacion.json

ATENCION: se reemplazarán todos los alumnos existentes.
¿Deseas continuar? (S/N): S

Alumnos importados correctamente.
```

### Gestión de errores

Utiliza `try-catch` en `Main` para capturar las posibles excepciones de entrada y salida.

Por ejemplo:

- El archivo JSON no existe.
- El contenido del archivo JSON es incorrecto.
- No se puede escribir en el archivo de destino.

Si se produce un error, muestra un mensaje comprensible y permite que el usuario continúe utilizando la aplicación.

No debemos mostrar un mensaje de confirmación si la operación ha fallado.

---

## 8. Preparar un archivo JSON para realizar pruebas

Crea un archivo llamado `importacion.json` dentro del directorio `datos`.

Copia el siguiente contenido:

```json
[
  {
    "nombre": "Mario",
    "edad": 21,
    "ciclo": "DAM"
  },
  {
    "nombre": "Laura",
    "edad": 23,
    "ciclo": "DAW"
  },
  {
    "nombre": "Elena",
    "edad": 19,
    "ciclo": "DAM"
  },
  {
    "nombre": "Pablo",
    "edad": 25,
    "ciclo": "ASIR"
  }
]
```

La estructura del directorio será:

```text
datos/
├── alumnos.txt
└── importacion.json
```

Utilizaremos este archivo para comprobar las dos modalidades de importación.

---

## 9. Comprobar el funcionamiento

### Prueba 1 — Exportar alumnos

1. Ejecutar la aplicación.
2. Registrar varios alumnos si todavía no existen.
3. Mostrar el listado de alumnos.
4. Exportarlos a `datos/exportacion.json`.
5. Abrir el archivo JSON.
6. Comprobar que contiene todos los alumnos almacenados.
7. Comprobar que el archivo TXT no se ha modificado.

### Prueba 2 — Importar añadiendo alumnos

1. Mostrar los alumnos existentes.
2. Importar el archivo `datos/importacion.json`.
3. Seleccionar la opción de añadir alumnos.
4. Mostrar nuevamente el listado.
5. Comprobar que aparecen los alumnos anteriores y los cuatro alumnos importados.
6. Comprobar el contenido de `alumnos.txt`.

### Prueba 3 — Importar reemplazando alumnos

1. Importar nuevamente `datos/importacion.json`.
2. Seleccionar la opción de reemplazar todos los alumnos.
3. Confirmar la operación.
4. Mostrar el listado.
5. Comprobar que solamente aparecen los cuatro alumnos del JSON.

Contenido esperado de `alumnos.txt`:

```text
Mario;21;DAM
Laura;23;DAW
Elena;19;DAM
Pablo;25;ASIR
```

### Prueba 4 — Cancelar una importación

1. Seleccionar la opción de importar reemplazando alumnos.
2. Introducir una ruta válida.
3. No confirmar la operación.
4. Comprobar que los alumnos existentes se conservan.

### Prueba 5 — Importar un archivo inexistente

1. Seleccionar la opción de importar alumnos.
2. Introducir una ruta que no existe.

```text
datos/no-existe.json
```

3. Comprobar que aparece un mensaje de error.
4. Comprobar que la aplicación continúa funcionando.
5. Comprobar que los alumnos existentes no se han modificado.

### Prueba 6 — Comprobar las funcionalidades anteriores

1. Registrar un nuevo alumno.
2. Mostrar todos los alumnos.
3. Eliminar un alumno por nombre.
4. Comprobar que la eliminación sigue funcionando correctamente.
5. Salir de la aplicación.
6. Ejecutarla nuevamente.
7. Comprobar que los datos siguen almacenados.

### Prueba 7 — Compilar mediante Maven

Ejecutar desde la raíz del proyecto:

```bash
mvn clean package
```

Comprobar que Maven puede compilar y empaquetar correctamente la nueva versión de la aplicación.

---

## 10. Preguntas para responder

1. ¿Qué dependencia hemos incorporado al proyecto Maven?
2. ¿Qué diferencia existe entre serializar y deserializar un objeto?
3. ¿Qué función cumple `ObjectMapper`?
4. ¿Por qué utilizamos `TypeReference` al recuperar una lista de alumnos?
5. ¿Por qué hemos creado un segundo repositorio en lugar de incorporar Jackson directamente a `AlumnoService`?
6. ¿Qué diferencia existe entre `guardarTodos()` y `sobrescribirTodos()`?
7. ¿Qué código de las versiones anteriores hemos podido reutilizar?
8. ¿Qué ventaja tiene reutilizar `sobrescribirTodos()` en la eliminación por nombre y en la importación?
9. ¿Por qué debemos leer completamente el JSON antes de sobrescribir el TXT?
10. ¿Qué clases tendríamos que modificar si quisiéramos incorporar la importación y exportación mediante otro formato?

---

## Restricciones

- Utilizar Java 21.
- Mantener Maven como herramienta de construcción del proyecto.
- Utilizar Jackson para trabajar con JSON.
- Mantener la arquitectura de tres capas.
- Mantener todas las funcionalidades de las versiones anteriores.
- Utilizar `ArrayList<Alumno>` para trabajar con listas de alumnos.
- Mantener el TXT como sistema principal de almacenamiento.
- Utilizar `try-with-resources` cuando trabajemos con los lectores y escritores del TXT.
- No construir ni interpretar JSON manualmente.
- No duplicar la lógica de escritura del archivo TXT.
- No utilizar Streams ni expresiones lambda.
- No utilizar `Scanner` fuera de `Main`.
- No acceder a archivos directamente desde `Main` ni desde `AlumnoService`.
- No mostrar mensajes por consola desde los repositorios ni desde el servicio.
- No utilizar Lombok ni otras dependencias adicionales.

Para simplificar esta versión, suponemos que los alumnos contenidos en los archivos JSON tienen datos válidos y permitiremos registros duplicados al importar.

---

**Objetivo final:** ampliar una aplicación existente para permitir el intercambio de información mediante JSON, reutilizando el código desarrollado anteriormente y manteniendo separadas las responsabilidades de cada capa.

Esta será nuestra **versión 1.3**. Conservaremos el proyecto para incorporar nuevas funcionalidades en próximas clases.