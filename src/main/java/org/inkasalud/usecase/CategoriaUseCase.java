package org.inkasalud.usecase;

import java.util.List;
import java.util.Optional;
import org.inkasalud.entity.bean.Categoria;

public interface CategoriaUseCase {
    Categoria Registrar(Categoria categoria);
    List<Categoria> Listar();
    Optional<Categoria> BuscarPorId(Long id);
    void EliminarPorId(Long id);
    Categoria Actualizar(Long id, Categoria categoria);
    Optional<Categoria> BuscarPorNombreExacto(String nombre);
}
