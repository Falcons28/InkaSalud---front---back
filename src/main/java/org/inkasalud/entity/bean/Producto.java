package org.inkasalud.entity.bean;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    public Long idProducto;

    @Column(name = "nombre", nullable = false)
    public String nombre;

    @Column(name = "descripcion")
    public String descripcion;

    @Column(name = "precio", nullable = false)
    public Double precio;

    @Column(name = "stock", nullable = false)
    public Integer stock;

    @Column(name = "fecha_vencimiento")
    public LocalDate fechaVencimiento;

    @Column(name = "ruta_imagen")
    public String rutaImagen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categoria", nullable = true) 
    private Categoria categoria;
}
