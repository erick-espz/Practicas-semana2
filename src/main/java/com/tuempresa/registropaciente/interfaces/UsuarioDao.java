package com.tuempresa.registropaciente.interfaces;

import com.tuempresa.registropaciente.modelos.Usuario;

import java.util.Optional;

public interface UsuarioDao extends Crud<Usuario, Integer> {
    Optional<Usuario> buscarPorUsername(String username);
}