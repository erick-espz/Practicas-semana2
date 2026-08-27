package com.tuempresa.registropaciente;

import com.tuempresa.registropaciente.dao.UsuarioFileDao;
import com.tuempresa.registropaciente.interfaces.UsuarioDao;
import com.tuempresa.registropaciente.modelos.Usuario;
import com.tuempresa.registropaciente.util.PasswordUtil;

import java.util.Optional;

public class LoginService {

    private final UsuarioDao usuarioDao;

    public LoginService() {
        this(new UsuarioFileDao());
    }

    public LoginService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    public boolean autenticar(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        Optional<Usuario> usuario = usuarioDao.buscarPorUsername(username.trim());
        return usuario.filter(u -> PasswordUtil.coincide(password, u.getPasswordHash())).isPresent();
    }
}