package com.cesur.gestionalumnos;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

import com.cesur.gestionalumnos.model.Alumno;
import com.cesur.gestionalumnos.repository.AlumnoJsonRepository;
import com.cesur.gestionalumnos.repository.AlumnoRepository;
import com.cesur.gestionalumnos.service.AlumnoService;


public class Main {
    public static void main(String[] args) {
        Path ruta = Path.of("datos", "alumnos.txt");

        Scanner sc = new Scanner(System.in);
        AlumnoRepository repository = new AlumnoRepository(ruta);
        AlumnoJsonRepository jsonRepository = new AlumnoJsonRepository();
        AlumnoService service = new AlumnoService(repository, jsonRepository);
        
        int option = -1, edad = -1;
        String nombre = null, ciclo = null;

        do {
            System.out.println("===== GESTION DE ALUMNOS =====");
            System.out.println("1. Registrar alumno");
            System.out.println("2. Mostrar alumnos");
            System.out.println("3. Eliminar alumno por nombre");
            System.out.println("4. Exportar alumnos a JSON");
            System.out.println("5. Importar alumnos desde JSON");
            System.out.println("6. Buscar alumno por nombre");
            System.out.println("7. Buscar alumno por ciclo");
            System.out.println("8. Modificar alumno por nombre");
            System.out.println("9. Exportar alumnos por ciclo a JSON");
            System.out.println("10. Mostrar estadisticas");
            System.out.println("0. Salir");
            System.out.print("Selecciona una opcion: ");

            try {
                option = sc.nextInt();
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("==============================");
                System.out.println("Opción inválida");
                sc.nextLine();
                continue;
            }

            switch (option) {
                case 1: 
                    try {
                        System.out.print("Introduce el nombre: ");
                        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
                            nombre = sc.nextLine();
                        } else {
                            System.out.println("==============================");
                            System.out.println("Valor inválido");
                            continue;
                        }
                        
                        System.out.print("Introduce la edad: ");
                        edad = sc.nextInt();

                        sc.nextLine();
                        System.out.print("Introduce el ciclo: ");
                        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
                            ciclo = sc.nextLine();
                        } else {
                            System.out.println("==============================");
                            System.out.println("Valor inválido");
                            continue;
                        }
                        
                    } catch (Exception e) {
                        System.out.println("==============================");
                        System.out.println("Valor inválido");
                        sc.nextLine();
                        continue;
                    }

                    try {
                        service.registrarAlumno(nombre, edad, ciclo);
                        System.out.println("El alumno se registro correctamente!");
                    } catch (IOException e) {
                        System.out.println("==============================");
                        System.out.println("Algo falló! El alumno no se registro.");
                    }
                    
                    break;

                case 2:
                    try {
                        ArrayList<Alumno> alumnos = service.listarAlumno();

                        if (alumnos.isEmpty()) {
                            System.out.println("==============================");
                            System.out.println("No hay alumnos registrados.");
                        } else {
                            System.out.println("===== ALUMNOS REGISTRADOS =====");
                            for (Alumno alumno : alumnos) {
                                System.out.println(alumno);
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("==============================");
                        System.out.println("Algo falló! No se muestran los alumnos");
                    }

                    break;

                case 3: 
                    eliminarAlumno(sc, service);   
                    break;
                
                case 4:
                    exportarJson(sc, service); 
                    break;

                case 5:
                    importarJson(sc, service);                                    
                    break;

                case 6:
                    buscarAlumno(sc, service);                                    
                    break;

                case 7: 
                    buscarPorCiclo(sc, service);               
                    break;
                
                case 8:
                    modificarPorNombre(sc, service);
                    break;

                case 9:
                    exportarPorCiclo(sc, service);
                    break;
                
                case 10:
                    mostrarEstadisticas(service);
                    break;

                case 0:
                    break;
            }
        } while (option != 0);
        System.out.println("==============================");
        System.out.println("Saliendo del programa...");
    }

    private static void buscarAlumno(Scanner sc, AlumnoService service) {
        String nombre;
        
        System.out.print("Introduce un nombre a buscar: ");
        
        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
            nombre = sc.nextLine();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }

        try {
            ArrayList<Alumno> resultado = service.buscarPorNombre(nombre);

            if (resultado.isEmpty()) {
                System.out.println("==============================");
                System.out.println("No se encontró ningun alumno.");
            } else {
                System.out.println("==============================");
                for (Alumno alumno : resultado) {
                    System.out.println(alumno);
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void buscarPorCiclo(Scanner sc, AlumnoService service) {
        String ciclo;
        
        System.out.print("Introduce un ciclo a buscar: ");
        
        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
            ciclo = sc.nextLine();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }

        try {
            ArrayList<Alumno> resultado = service.buscarPorCiclo(ciclo);

            if (resultado.isEmpty()) {
                System.out.println("==============================");
                System.out.println("No se encontró ningun alumno.");
            } else {
                System.out.println("==============================");
                for (Alumno alumno : resultado) {
                    System.out.println(alumno);
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void modificarPorNombre(Scanner sc, AlumnoService service) {
        String nombreOriginal, nombreCambiar, cicloCambiar;
        int edadCambiar;
        
        System.out.print("Introduce el nombre del alumno a modificar: ");
        
        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
            nombreOriginal = sc.nextLine();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }

        System.out.print("Introduce el nuevo nombre: ");
        
        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
            nombreCambiar = sc.nextLine();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }

        System.out.print("Introduce la nueva edad: ");

        if (sc.hasNextInt()) {
            edadCambiar = sc.nextInt();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }
        
        sc.nextLine();

        System.out.print("Introduce el nuevo ciclo: ");
        
        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
            cicloCambiar = sc.nextLine();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }

        try {
            ArrayList<Alumno> resultado = service.buscarPorNombre(nombreOriginal);

            if (resultado.isEmpty()) {
                System.out.println("==============================");
                System.out.println("No se encontró ningun alumno.");
            } else {
                if (service.modificarPorNombre(nombreOriginal, nombreCambiar, edadCambiar, cicloCambiar)) {
                    System.out.println("==============================");
                    System.out.println("Alumno modificado correctamente!");
                } else {
                    System.out.println("==============================");
                    System.out.println("Ocurrió un error, no se modificó el alumno.");
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void eliminarAlumno(Scanner sc, AlumnoService service) {
        String nombre;
        
        System.out.print("Introduce el nombre de un alumno a eliminar: ");
        
        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
            nombre = sc.nextLine();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }

        try {
            boolean eliminado = service.eliminarAlumno(nombre);

            if (eliminado) {
                System.out.println("==============================");
                System.out.println("Alumno eliminado correctamente!");
            } else {
                System.out.println("==============================");
                System.out.println("No se encontró al alumno.");
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void exportarJson(Scanner sc, AlumnoService service) {

        System.out.print("Introduce la ruta del archivo JSON destino: ");
        String nombreArchivo = sc.nextLine();

        Path rutaJson = Path.of(nombreArchivo);

        try {
            service.exportarAlumnos(rutaJson);
            System.out.println("==============================");
            System.out.println("Alumnos exportados correctamente.");
        } catch (IOException e) {
            System.out.println("==============================");
            System.out.println("Algo falló! No se exportaron los alumnos");
        }
    }

    private static void exportarPorCiclo(Scanner sc, AlumnoService service) {
        String ciclo;
        
        System.out.print("Introduce un ciclo a buscar: ");
        
        if (!sc.hasNextInt() || !sc.hasNextDouble()) {
            ciclo = sc.nextLine();
        } else {
            System.out.println("==============================");
            System.out.println("Valor inválido");
            return;
        }

        System.out.print("Introduce la ruta del archivo JSON destino: ");
        String nombreArchivo = sc.nextLine();

        Path rutaJson = Path.of(nombreArchivo);

        try {
            service.exportarPorCiclo(rutaJson, ciclo);
            System.out.println("==============================");
            System.out.println("Alumnos exportados correctamente.");
        } catch (IOException e) {
            System.out.println("==============================");
            System.out.println("Algo falló! No se exportaron los alumnos");
        }
    }

    public static void importarJson(Scanner sc, AlumnoService service) {
        int option = -1;
        String nombreArchivo = "";
        Path rutaJson;

        System.out.println("======= IMPORTAR ALUMNOS =======");
        System.out.println("\n1. Añadir alumnos a los existentes");
        System.out.println("2. Reemplazar todos los alumnos");
        System.out.println("3. Cancelar\n");
        System.out.print("Selecciona una opcion: ");

        try {
                option = sc.nextInt();
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("==============================");
                System.out.println("Opción inválida");
                sc.nextLine();
                return;
            }

        switch (option) {

            case 1:
                System.out.print("Introduce la ruta del archivo JSON destino: ");
                nombreArchivo = sc.nextLine();

                rutaJson = Path.of(nombreArchivo);

                try {
                    service.importarAlumnos(rutaJson);
                    System.out.println("==============================");
                    System.out.println("Alumnos importados correctamente.");
                } catch (IOException e) {
                    System.out.println("==============================");
                    System.out.println("Algo falló! No se importaron los alumnos");
                }
                break;

            case 2:
                System.out.print("Introduce la ruta del archivo JSON destino: ");
                nombreArchivo = sc.nextLine();

                rutaJson = Path.of(nombreArchivo);

                System.out.println("[WARNING] Se reemplazarán todos los alumnos existentes");
                System.out.print("¿Deseas continuar? (S/N): ");
                String confirmacion = sc.nextLine();

                switch (confirmacion.toLowerCase()) {
                    case "s":
                        try {
                        service.importarYReemplazarAlumnos(rutaJson);
                        System.out.println("==============================");
                        System.out.println("Alumnos reemplazados correctamente.");
                        } catch (IOException e) {
                            System.out.println("==============================");
                            System.out.println("Algo falló! No se reemplazaron los alumnos");
                        }
                        break;
                    case "n":
                        System.out.println("==============================");
                        System.out.println("Los alumnos no se reemplazaron.");
                        break;
                    default:
                        System.out.println("==============================");
                        System.out.println("Opción inválida. No se reemplazó ningun alumno");
                }
                
                break;

            case 3:
                System.out.println("==============================");
                System.out.println("Reemplazo de alumnos cancelado.");
        }
    }

    public static void mostrarEstadisticas(AlumnoService service) {
        try {
            System.out.println("======== ESTADISTICAS ========");
            System.out.println("\nTotal de alumnos: " + service.numeroAlumnos());
            System.out.println("Edad media: " + service.edadMedia());
            System.out.println("\nAlumno de mayor edad:");
            Alumno mayor = service.mayorEdad();
            if (mayor == null) {
                System.out.println("No se encontro ningun alumno");
            } else {
                System.out.println(mayor);
            }
            System.out.println("\nAlumno de menor edad:");
            Alumno menor = service.menorEdad();
            if (menor == null) {
                System.out.println("No se encontro ningun alumno");
            } else {
                System.out.println(menor + "\n");
            }
        } catch (IOException e) {
            System.out.println("==============================");
            System.out.println("Algo falló! No se pudieron mostrar las estadisticas.");
        }
    }
}
