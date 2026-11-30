package com.cesur.gestionalumnos.repository;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

import com.cesur.gestionalumnos.model.Alumno;

public class AlumnoRepository {
    private Path ruta;

    public AlumnoRepository(Path ruta) {
        this.ruta = ruta;
    }

    public void guardar(Alumno alumno) throws IOException {
        String formatAlumno = 
        alumno.getNombre() + ";" +
        alumno.getEdad() + ";" +
        alumno.getCiclo();
        Files.createDirectories(ruta.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(ruta, 
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND)) {
            
            bw.write(formatAlumno);
            bw.newLine();
        }
    }

    public void guardarTodos(ArrayList<Alumno> alumnos) throws IOException {
        for (Alumno alumno : alumnos) {
            guardar(alumno);
        }
    }

    public void sobrescribirTodos(ArrayList<Alumno> alumnos) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(ruta, 
                StandardOpenOption.CREATE, 
                StandardOpenOption.TRUNCATE_EXISTING)) {
                
                    for (Alumno alumno : alumnos) {

                        String alumnoFormato = 
                        alumno.getNombre() + ";" + 
                        alumno.getEdad() + ";" + 
                        alumno.getCiclo();

                        bw.write(alumnoFormato);
                        bw.newLine();

                    }
        }
    }

    public ArrayList<Alumno> obtenerTodos() throws IOException {
        ArrayList<Alumno> alumnos = new ArrayList<>();

        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }

        try (BufferedReader br = Files.newBufferedReader(ruta)) {

            String linea = br.readLine();
            while (linea != null) {

                String[] campos = linea.split(";");

                String nombre = campos[0];
                int edad = Integer.parseInt(campos[1]);
                String ciclo = campos[2];

                alumnos.add(new Alumno(nombre, edad, ciclo));

                linea = br.readLine();
            }
        }

        return alumnos;
    }

    public ArrayList<Alumno> buscarPorNombre(String nombre) throws IOException {
        ArrayList<Alumno> encontrados = new ArrayList<>();
        ArrayList<Alumno> alumnos = obtenerTodos();

        for (Alumno alumno : alumnos) {
            if (alumno.getNombre().toLowerCase().contains(nombre.toLowerCase())) {
                encontrados.add(alumno);
            }
        }

        return encontrados;
    }

    public ArrayList<Alumno> buscarPorCiclo(String ciclo) throws IOException {
        ArrayList<Alumno> encontrados = new ArrayList<>();
        ArrayList<Alumno> alumnos = obtenerTodos();
        
        for (Alumno alumno : alumnos) {
            if (alumno.getCiclo().toLowerCase().contains(ciclo.toLowerCase())) {
                    encontrados.add(alumno);
            }
        }

        return encontrados;
    }

    public boolean modificarPorNombre(String nombreOriginal, String nombreCambiar, 
        int edadCambiar, String cicloCambiar) throws IOException {

        ArrayList<Alumno> alumnos = obtenerTodos();
        boolean modificado = false;

        if (alumnos.isEmpty()) {
            modificado = false;
            return modificado;
        } else {
            for (int i = 0; i < alumnos.size(); i++) {
                if (alumnos.get(i).getNombre().equalsIgnoreCase(nombreOriginal)) {
                    alumnos.get(i).setNombre(nombreCambiar);
                    alumnos.get(i).setEdad(edadCambiar);
                    alumnos.get(i).setCiclo(cicloCambiar);
                    modificado = true;
                    break;
                }
            }  
        }

        if (modificado) {
            sobrescribirTodos(alumnos);
        }

        return modificado;
    }

    public boolean eliminarPorNombre(String nombre) throws IOException {
        ArrayList<Alumno> alumnos = obtenerTodos();
        boolean eliminado = false;

        for (int i = 0; i < alumnos.size(); i++) {
            if (alumnos.get(i).getNombre().equalsIgnoreCase(nombre)) {
                alumnos.remove(i);
                eliminado = true;
                break;
            }
        }

        if (eliminado) {
            sobrescribirTodos(alumnos);
        }

        return eliminado;
    }

    /*
        ESTADISTICAS    
    */

    public int numeroAlumnos() {
        int contador = 0;

        try {
            ArrayList<Alumno> alumnos = obtenerTodos();

            for (Alumno alumno : alumnos) {
                contador++;
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        
        return contador;
    }

    public double edadMedia() {
        int edad = 0;
        int numAlumnos = numeroAlumnos();

        try {
            ArrayList<Alumno> alumnos = obtenerTodos();

            for (Alumno alumno : alumnos) {
                edad += alumno.getEdad();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        
        if (numAlumnos == 0) {
            return 0;
        }
        return (double) edad / numAlumnos;
    }

    public Alumno mayorEdad() {
        int mayorEdad = 0;
        Alumno alumnoMayor = new Alumno();

        try {
            ArrayList<Alumno> alumnos = obtenerTodos();
            if (alumnos.isEmpty()) {
                return null;
            }
            for (Alumno alumno : alumnos) {
                if (mayorEdad < alumno.getEdad()) {
                    mayorEdad = alumno.getEdad();
                    alumnoMayor = alumno;
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        
        return alumnoMayor;
    }

    public Alumno menorEdad() {
        int menorEdad;
        Alumno alumnoMenor = new Alumno();

        try {
            ArrayList<Alumno> alumnos = obtenerTodos();
            if (alumnos.isEmpty()) {
                return null;
            }
            menorEdad = alumnos.get(0).getEdad();
            alumnoMenor = alumnos.get(0);
            for (Alumno alumno : alumnos) {
                if (menorEdad > alumno.getEdad()) {
                    menorEdad = alumno.getEdad();
                    alumnoMenor = alumno;
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        
        return alumnoMenor;
    }
}
