package org.inkasalud.usecase;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Producto;
import org.springframework.web.multipart.MultipartFile;

public interface ProductoUseCase {
    Producto Registrar(Producto producto, MultipartFile imagenFile, Long idCategoria) throws IOException;
    Producto Actualizar(Long id, Producto producto, MultipartFile imagenFile, Long idCategoria) throws IOException;

    List<Producto> Listar();
    Optional<Producto> BuscarPorId(Long id);
    void EliminarPorId(Long id);
    List<Producto> BuscarPorNombre(String nombre);
    List<Producto> BuscarPorStockMenorQue(Integer cantidad);
    List<Producto> BuscarPorPrecioEntre(Double minPrecio, Double maxPrecio);
    Optional<Producto> BuscarPorNombreExacto(String nombre);
}
