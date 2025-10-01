package org.inkasalud.entity.dto;

import lombok.Data;
import java.util.List;

import org.inkasalud.entity.bean.DetalleVenta;

@Data
public class VentaRequestDTO {
    private Long idCliente;
    private Long idFarmaceutico;
    private List<DetalleVentaRequestDTO> detalles;

}