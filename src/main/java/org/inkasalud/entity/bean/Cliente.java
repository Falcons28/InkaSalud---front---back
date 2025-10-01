package org.inkasalud.entity.bean;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "cliente")
public class Cliente {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_cliente")
	public Long idCliente;
	
	@Column(name = "nombre")
	public String nombre;
	
	@Column(name = "apellido")
	public String apellido;
	
	@Column (name = "dni")
	private String dni;

	@Column (name = "telefono")
	private String telefono;

	@Column (name = "direccion")
	private String direccion;

	@Column (name = "email")
	private String email;
}
