package com.tuempresa.registropaciente.dao;

import com.tuempresa.registropaciente.interfaces.UsuarioDao;
import com.tuempresa.registropaciente.modelos.Usuario;
import com.tuempresa.registropaciente.util.PasswordUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioFileDao implements UsuarioDao {

    private static final String DELIMITADOR = ";";
    private final Path archivo;

    public UsuarioFileDao() {
        this(Paths.get(System.getProperty("user.home"), ".registropaciente", "usuarios.csv"));
    }

    public UsuarioFileDao(Path archivo) {
        this.archivo = archivo;
        crearAdminPorDefectoSiNoExiste();
    }

    private void crearAdminPorDefectoSiNoExiste() {
        if (Files.exists(archivo)) {
            return;
        }
        Usuario admin = new Usuario(1, "admin", PasswordUtil.hashearConSalNueva("admin123"));
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(admin);
        guardarTodos(usuarios);
    }

    @Override
    public void agregar(Usuario entidad) {
        List<Usuario> usuarios = listarTodos();
        usuarios.add(entidad);
        guardarTodos(usuarios);
    }

    @Override
    public void actualizar(Usuario entidad) {
        List<Usuario> usuarios = listarTodos();
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getId() == entidad.getId()) {
                usuarios.set(i, entidad);
                break;
            }
        }
        guardarTodos(usuarios);
    }

    @Override
    public void eliminar(Integer id) {
        List<Usuario> usuarios = listarTodos();
        usuarios.removeIf(u -> u.getId() == id);
        guardarTodos(usuarios);
    }

    @Override
    public Optional<Usuario> buscarPorId(Integer id) {
        return listarTodos().stream().filter(u -> u.getId() == id).findFirst();
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return listarTodos().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    @Override
    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return usuarios;
        }
        try {
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                if (linea.isBlank()) continue;
                String[] campos = linea.split(DELIMITADOR, -1);
                if (campos.length < 3) continue;
                usuarios.add(new Usuario(Integer.parseInt(campos[0]), campos[1], campos[2]));
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer el archivo de usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    private void guardarTodos(List<Usuario> usuarios) {
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            List<String> lineas = new ArrayList<>();
            for (Usuario u : usuarios) {
                lineas.add(String.join(DELIMITADOR,
                        String.valueOf(u.getId()), u.getUsername(), u.getPasswordHash()));
            }
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("No se pudo guardar el archivo de usuarios: " + e.getMessage());
        }
    }
}