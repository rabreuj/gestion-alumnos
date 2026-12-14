# Sistema de gestión de alumnos (versión 1.4)

## Objetivos

En esta versión vamos a ampliar las funcionalidades de nuestra aplicación utilizando los conocimientos adquiridos durante las versiones anteriores.

No incorporaremos nuevas tecnologías ni dependencias. Nos centraremos en:

- Reutilización de código.
- Separación de responsabilidades.
- Manipulación de colecciones de objetos.
- Búsqueda, modificación y filtrado de información.
- Mantenimiento y ampliación de una aplicación existente.

A diferencia de las versiones anteriores, dispondrás de mayor autonomía para decidir cómo implementar cada funcionalidad.

---

## 1. Buscar alumnos por ciclo formativo

Añade una opción al menú que permita buscar todos los alumnos matriculados en un determinado ciclo formativo.

### Requisitos

- Solicitar al usuario el ciclo formativo.
- Ignorar las diferencias entre mayúsculas y minúsculas.
- Mostrar todos los alumnos que coincidan con la búsqueda.
- Informar al usuario si no se encuentra ningún alumno.

### Indicaciones de implementación

- Reutiliza el método `obtenerTodos()` de `AlumnoRepository`.
- Implementa la lógica de búsqueda y filtrado en `AlumnoService`.
- El método del servicio deberá devolver una lista con los alumnos encontrados.
- La solicitud de datos y la presentación de los resultados se realizarán desde `Main`.

No es necesario implementar una nueva operación de lectura en el repositorio.

### Ejemplo de ejecución

```text
Introduce el ciclo formativo: DAM

Alumnos encontrados:

Ana - 20 años - DAM
Pedro - 22 años - DAM
Lucia - 19 años - DAM
```

---

## 2. Modificar un alumno por nombre

Añade una opción que permita modificar los datos de un alumno que ya se encuentra registrado.

### Requisitos

- Solicitar el nombre del alumno que se desea modificar.
- Ignorar las diferencias entre mayúsculas y minúsculas durante la búsqueda.
- Permitir introducir un nuevo nombre, edad y ciclo formativo.
- Guardar los cambios de forma permanente.
- Informar al usuario del resultado de la operación.
- Si existen varios alumnos con el mismo nombre, será suficiente modificar el primero.

### Indicaciones de implementación

- Reutiliza `obtenerTodos()` para recuperar los alumnos almacenados.
- Utiliza los setters de la clase `Alumno` para modificar sus atributos.
- Reutiliza `sobrescribirTodos()` para guardar la lista actualizada.
- La lógica de búsqueda y modificación deberá implementarse en `AlumnoService`.
- La interacción con el usuario deberá realizarse desde `Main`.

No debes implementar nuevamente la lógica de lectura o sobrescritura del archivo TXT.

### Ejemplo de ejecución

```text
Introduce el nombre del alumno: Ana

Introduce el nuevo nombre: Ana Maria
Introduce la nueva edad: 21
Introduce el nuevo ciclo: DAW

Alumno modificado correctamente.
```

---

## 3. Exportar alumnos de un ciclo formativo a JSON

Actualmente nuestra aplicación permite exportar todos los alumnos a un archivo JSON.

Vamos a ampliar esta funcionalidad para permitir exportar únicamente los alumnos de un determinado ciclo formativo.

### Requisitos

- Solicitar el ciclo formativo.
- Solicitar la ruta del archivo JSON de destino.
- Exportar únicamente los alumnos que pertenezcan al ciclo indicado.
- Informar al usuario del resultado de la operación.
- Si no existen alumnos del ciclo indicado, informar al usuario y no generar el archivo.

### Indicaciones de implementación

Para implementar esta funcionalidad, ya disponemos de los métodos necesarios:

- El método de búsqueda por ciclo desarrollado en el apartado 1.
- El método `escribir()` de `AlumnoJsonRepository`.

Deberás combinar ambos métodos desde `AlumnoService`.

No debes duplicar la lógica de búsqueda ni implementar nuevamente la serialización mediante Jackson.

Tampoco será necesario modificar `AlumnoJsonRepository`.

### Ejemplo de ejecución

```text
Introduce el ciclo formativo: DAM

Introduce la ruta del archivo JSON:
datos/alumnos-dam.json

Alumnos exportados correctamente.
```

El archivo generado deberá contener exclusivamente los alumnos matriculados en DAM.

---

## 4. Mostrar estadísticas

Añade una opción que permita consultar información estadística sobre los alumnos almacenados.

### Requisitos

Mostrar la siguiente información:

- Número total de alumnos.
- Edad media de los alumnos.
- Alumno de mayor edad.
- Alumno de menor edad.

Si no existen alumnos registrados, deberá mostrarse un mensaje informativo.

### Indicaciones de implementación

- Reutiliza el método `obtenerTodos()`.
- Realiza los cálculos desde `AlumnoService`.
- Devuelve los resultados necesarios a la capa de presentación.
- Los mensajes y la presentación de los resultados deberán realizarse desde `Main`.
- Evita leer varias veces el archivo si puedes realizar los cálculos utilizando una misma lista de alumnos.

Puedes decidir cómo organizar los métodos necesarios para implementar esta funcionalidad.

### Ejemplo de ejecución

```text
===== ESTADISTICAS =====

Total de alumnos: 5
Edad media: 21.4 años

Alumno de mayor edad:
Carlos - 25 años - ASIR

Alumno de menor edad:
Lucia - 19 años - DAM
```

---

## 5. Actualizar el menú principal

Incorpora las nuevas funcionalidades al menú, manteniendo todas las opciones anteriores.

El resultado deberá ser similar al siguiente:

```text
===== GESTION DE ALUMNOS =====

1. Registrar alumno
2. Mostrar alumnos
3. Eliminar alumno por nombre
4. Exportar alumnos a JSON
5. Importar alumnos desde JSON
6. Buscar alumnos por ciclo
7. Modificar alumno por nombre
8. Exportar alumnos por ciclo a JSON
9. Mostrar estadisticas
0. Salir
```

Adapta la estructura de control del menú para incorporar las nuevas opciones.

---

## 6. Separación de responsabilidades

Debemos mantener la arquitectura desarrollada durante las versiones anteriores.

| Clase | Responsabilidad |
|---|---|
| `Main` | Solicitar información y mostrar resultados |
| `AlumnoService` | Búsquedas, modificaciones, cálculos y coordinación de operaciones |
| `AlumnoRepository` | Lectura y escritura de archivos TXT |
| `AlumnoJsonRepository` | Lectura y escritura de archivos JSON |
| `Alumno` | Representación de los datos de un alumno |

En esta versión, la mayor parte de las modificaciones se realizarán en `AlumnoService` y `Main`.

Los repositorios ya disponen de las operaciones necesarias para implementar las nuevas funcionalidades.

---

## 7. Comprobar el funcionamiento

Realiza las siguientes pruebas:

- Buscar alumnos de un ciclo existente.
- Buscar alumnos de un ciclo inexistente.
- Modificar un alumno existente.
- Intentar modificar un alumno inexistente.
- Reiniciar la aplicación y comprobar que las modificaciones se conservan.
- Exportar los alumnos de un ciclo y comprobar el contenido del JSON.
- Consultar las estadísticas con varios alumnos.
- Consultar las estadísticas cuando no existan alumnos registrados.
- Comprobar que todas las funcionalidades anteriores siguen funcionando.

---

## 8. Preguntas

1. ¿Qué métodos de las versiones anteriores has podido reutilizar?
2. ¿Ha sido necesario modificar los repositorios? Justifica tu respuesta.
3. ¿Por qué podemos incorporar nuevas funcionalidades sin modificar la lógica de lectura y escritura de los archivos?
4. ¿Qué ventajas tiene separar la lógica de negocio de la interacción con el usuario?
5. ¿Qué inconvenientes puede tener recuperar todos los alumnos del archivo cada vez que queremos buscar o modificar uno?

---

## Restricciones

- Utilizar Java 21.
- Mantener Maven y Jackson.
- No incorporar nuevas dependencias.
- Mantener la arquitectura en tres capas.
- Mantener todas las funcionalidades anteriores.
- No duplicar código existente.
- No acceder directamente a los archivos desde `Main` ni desde `AlumnoService`.
- No utilizar `Scanner` fuera de `Main`.
- No mostrar mensajes por consola desde el servicio ni desde los repositorios.
- No utilizar Streams ni expresiones lambda.

---

## Finalización

Una vez completadas las funcionalidades:

1. Actualiza la versión del proyecto en `pom.xml` a `1.4.0`.
2. Comprueba que el proyecto compila correctamente mediante `mvn clean package`.
3. Realiza un commit con las modificaciones.

Esta será la última versión de nuestra aplicación antes de incorporar la persistencia mediante bases de datos relacionales.