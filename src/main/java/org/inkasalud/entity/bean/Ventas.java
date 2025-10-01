package org.inkasalud.entity.bean;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "ventas")
@EqualsAndHashCode(of = "idVenta") 
public class Ventas { 

	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	 @Column(name = "id_venta")
	private Long idVenta;

	@ManyToOne(fetch = FetchType.EAGER)
	 @JoinColumn(name = "id_cliente")
	 private Cliente cliente;

	 @ManyToOne(fetch = FetchType.EAGER)
	 @JoinColumn(name = "id_farmaceutico")
	private Farmaceutico farmaceutico;

	@Column(name = "fecha_venta", nullable = false)
	private LocalDateTime fechaVenta;

	@Column(name = "total", nullable = false)
	 private Double total;

	@OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private List<DetalleVenta> detalles;
	
}