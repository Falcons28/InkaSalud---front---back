package org.inkasalud.usecase;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Cliente;
import org.springframework.stereotype.Component;

@Component
public interface ClienteUseCase {
	public Cliente Registrar(Cliente cliente);

	public List<Cliente> Listar();
	
	public Cliente Actualizar(Long id , Cliente cliente);

	public Optional<Cliente> BuscarPorId(Long id);

	public void EliminarPorId(Long id);
	
	public List<Cliente> BuscarPorDni(String dni);
}
