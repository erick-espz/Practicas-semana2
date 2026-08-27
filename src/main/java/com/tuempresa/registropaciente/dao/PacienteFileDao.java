package com.tuempresa.registropaciente.dao;

import com.tuempresa.registropaciente.interfaces.PacientesDao;
import com.tuempresa.registropaciente.modelos.Paciente;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PacienteFileDao implements PacientesDao {

    private static final String DELIMITADOR = ";";
    private final Path archivo;

    public PacienteFileDao() {
        this(Paths.get(System.getProperty("user.home"), ".registropaciente", "pacientes.csv"));
    }

    public PacienteFileDao(Path archivo) {
        this.archivo = archivo;
    }

    @Override
    public void agregar(Paciente entidad) {
        List<Paciente> pacientes = listarTodos();
        pacientes.add(entidad);
        guardarTodos(pacientes);
    }

    @Override
    public void actualizar(Paciente entidad) {
        List<Paciente> pacientes = listarTodos();
        for (int i = 0; i < pacientes.size(); i++) {
            if (pacientes.get(i).getId() == entidad.getId()) {
                pacientes.set(i, entidad);
                break;
            }
        }
        guardarTodos(pacientes);
    }

    @Override
    public void eliminar(Integer id) {
        List<Paciente> pacientes = listarTodos();
        pacientes.removeIf(p -> p.getId() == id);
        guardarTodos(pacientes);
    }

    @Override
    public Optional<Paciente> buscarPorId(Integer id) {
        return listarTodos().stream()
                .filter(p -> p.getId() == id)
                .findFirst();
    }

    @Override
    public List<Paciente> listarTodos() {
        List<Paciente> pacientes = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return pacientes;
        }
        try {
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                if (linea.isBlank()) continue;
                String[] campos = linea.split(DELIMITADOR, -1);
                if (campos.length < 4) continue;
                Paciente p = new Paciente();
                p.setId(Integer.parseInt(campos[0]));
                p.setNombres(campos[1]);
                p.setApellidos(campos[2]);
                p.setFechaNacimiento(LocalDate.parse(campos[3]));
                pacientes.add(p);
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer el archivo de pacientes: " + e.getMessage());
        }
        return pacientes;
    }

    private void guardarTodos(List<Paciente> pacientes) {
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            List<String> lineas = new ArrayList<>();
            for (Paciente p : pacientes) {
                lineas.add(String.join(DELIMITADOR,
                        String.valueOf(p.getId()),
                        limpiar(p.getNombres()),
                        limpiar(p.getApellidos()),
                        p.getFechaNacimiento().toString()
                ));
            }
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("No se pudo guardar el archivo de pacientes: " + e.getMessage());
        }
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.replace(DELIMITADOR, ",");
    }
}