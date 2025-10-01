package org.inkasalud.persistence;

import java.util.List;

import org.inkasalud.entity.bean.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {
    List<DetalleVenta> findByVentaIdVenta(Long idVenta);
    List<DetalleVenta> findByProductoIdProducto(Long idProducto);
}
