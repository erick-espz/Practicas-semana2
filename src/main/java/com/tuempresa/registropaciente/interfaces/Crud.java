package com.tuempresa.registropaciente.interfaces;

import java.util.List;
import java.util.Optional;

public interface Crud<T, ID> {

    void agregar(T entidad);

    void actualizar(T entidad);

    void eliminar(ID id);

    Optional<T> buscarPorId(ID id);

    List<T> listarTodos();
}