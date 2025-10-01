package org.inkasalud.persistence;

import java.util.List;
import org.inkasalud.entity.bean.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    List<Producto> findByStockLessThan(Integer cantidad);

    List<Producto> findByPrecioBetween(Double minPrecio, Double maxPrecio);

    Producto findByNombre(String nombre);
}