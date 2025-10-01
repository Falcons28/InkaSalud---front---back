package org.inkasalud.usecase;

import org.inkasalud.entity.bean.DetalleVenta; 
import org.inkasalud.entity.bean.Ventas; 
import org.inkasalud.entity.dto.VentaRequestDTO; 

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VentasUseCase {
    
	Ventas registrar(VentaRequestDTO dto);
    List<Ventas> listar();
    Optional<Ventas> buscarPorId(Long id);
    void eliminarPorId(Long id);
    List<Ventas> buscarVentas(LocalDateTime desde, LocalDateTime hasta, Double minTotal, Double maxTotal);
    List<DetalleVenta> obtenerDetallesPorVentaId(Long idVenta);
    double calcularTotalGeneralVentas(List<Ventas> ventas);
}