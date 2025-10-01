package org.inkasalud.persistence;

import org.inkasalud.entity.bean.Ventas; 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional; 

@Repository
public interface VentasRepository extends JpaRepository<Ventas, Long>{


    /* Filtro por rango de fechas y monto */
    @Query("""
           SELECT v
           FROM Ventas v
           WHERE (:desde     IS NULL OR v.fechaVenta >= :desde)
             AND (:hasta     IS NULL OR v.fechaVenta <= :hasta)
             AND (:minTotal  IS NULL OR v.total      >= :minTotal)
             AND (:maxTotal  IS NULL OR v.total      <= :maxTotal)
           """)
    List<Ventas> findByFilters(@Param("desde")    LocalDateTime desde,
                               @Param("hasta")    LocalDateTime hasta,
                               @Param("minTotal") Double minTotal,
                               @Param("maxTotal") Double maxTotal);

    /* ► NUEVO 1: Ventas por cliente (más recientes primero) */
    @Query("""
           SELECT v
           FROM Ventas v
           JOIN FETCH v.cliente c
           WHERE c.idCliente = :idCliente
           ORDER BY v.fechaVenta DESC
           """)
    List<Ventas> findByClienteId(@Param("idCliente") Long idCliente);

    /* ► NUEVO 2: Ventas por farmacéutico (más recientes primero) */
    @Query("""
           SELECT v
           FROM Ventas v
           JOIN FETCH v.farmaceutico f
           WHERE f.idFarmaceutico = :idFarmaceutico
           ORDER BY v.fechaVenta DESC
           """)
    List<Ventas> findByFarmaceuticoId(@Param("idFarmaceutico") Long idFarmaceutico);
}