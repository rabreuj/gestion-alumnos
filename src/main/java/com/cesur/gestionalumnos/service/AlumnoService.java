package com.cesur.gestionalumnos.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

import com.cesur.gestionalumnos.model.Alumno;

import com.cesur.gestionalumnos.repository.*;

public class AlumnoService {
    private AlumnoRepository repository;
    private AlumnoJsonRepository jsonRepository;

    public AlumnoService (AlumnoRepository repository, 
        AlumnoJsonRepository jsonRepository) {

        this.repository = repository;
        this.jsonRepository = jsonRepository;
    }

    public void registrarAlumno(String nombre, int edad, String ciclo) throws IOException {
        Alumno alumno = new Alumno(nombre, edad, ciclo);
        repository.guardar(alumno);
    }
    
    public ArrayList<Alumno> listarAlumno() throws IOException {
        return repository.obtenerTodos();
    }

    public ArrayList<Alumno> buscarPorNombre (String nombre) throws IOException {
        ArrayList<Alumno> encontrados = repository.buscarPorNombre(nombre);
        return encontrados;
    }

    public ArrayList<Alumno> buscarPorCiclo (String ciclo) throws IOException {
        ArrayList<Alumno> encontrados = repository.buscarPorCiclo(ciclo);
        return encontrados;
    }

    public boolean modificarPorNombre(String nombreOriginal, String nombreCambiar, 
        int edadCambiar, String cicloCambiar) throws IOException {
        
        return repository.modificarPorNombre(nombreOriginal, nombreCambiar, edadCambiar, cicloCambiar);
    }

    public boolean eliminarAlumno(String nombre) throws IOException {
        return repository.eliminarPorNombre(nombre);
    }

    public void exportarAlumnos(Path ruta) throws IOException {
        ArrayList<Alumno> alumnos = repository.obtenerTodos();
        jsonRepository.escribir(ruta, alumnos);
    }

    public void exportarPorCiclo(Path ruta, String ciclo) throws IOException {
        ArrayList<Alumno> alumnos = buscarPorCiclo(ciclo);
        jsonRepository.escribir(ruta, alumnos);
    }

    public void importarAlumnos(Path ruta) throws IOException {
        ArrayList<Alumno> alumnos = jsonRepository.leer(ruta);
        repository.guardarTodos(alumnos);
    }

    public void importarYReemplazarAlumnos(Path ruta) throws IOException {
        ArrayList<Alumno> alumnos = jsonRepository.leer(ruta);
        repository.sobrescribirTodos(alumnos);
    }

/*
    ESTADISTICAS
*/

public int numeroAlumnos() throws IOException {
    return repository.obtenerTodos().size();
}

public double edadMedia() throws IOException {
    ArrayList<Alumno> alumnos = repository.obtenerTodos();
    if (alumnos.isEmpty()) {
        return 0;
    }
    int suma = 0;
    for (Alumno alumno : alumnos) {
        suma += alumno.getEdad();
    }
    return (double) suma / alumnos.size();
}

public Alumno mayorEdad() throws IOException {
    ArrayList<Alumno> alumnos = repository.obtenerTodos();
    if (alumnos.isEmpty()) {
        return null;
    }
    Alumno mayor = alumnos.get(0);
    for (Alumno alumno : alumnos) {
        if (alumno.getEdad() > mayor.getEdad()) {
            mayor = alumno;
        }
    }
    return mayor;
}

public Alumno menorEdad() throws IOException {
    ArrayList<Alumno> alumnos = repository.obtenerTodos();
    if (alumnos.isEmpty()) {
        return null;
    }
    Alumno menor = alumnos.get(0);
    for (Alumno alumno : alumnos) {
        if (alumno.getEdad() < menor.getEdad()) {
            menor = alumno;
        }
    }
    return menor;
}
}
