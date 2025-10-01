package org.inkasalud.entity.dto;

import lombok.Data;

@Data
public class DetalleVentaRequestDTO {
    private Long idProducto;
    private Integer cantidad;
}
