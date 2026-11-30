package com.cesur.gestionalumnos.repository;

import com.cesur.gestionalumnos.model.Alumno;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

public class AlumnoJsonRepository {
    private final ObjectMapper mapper;

    public AlumnoJsonRepository() {
        this.mapper = new ObjectMapper();
    }

    public ArrayList<Alumno> leer (Path ruta) throws IOException {
        return mapper.readValue(
            ruta.toFile(),                                  // origen
            new TypeReference<ArrayList<Alumno>>() {});     // tipo destino
    }

    public void escribir (Path ruta, ArrayList<Alumno> alumnos) throws IOException {
        mapper.writerWithDefaultPrettyPrinter() // JSON formateado con saltos e indentación
        .writeValue(ruta.toFile(), alumnos);
    }

}
