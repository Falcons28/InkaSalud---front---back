package org.inkasalud.model;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Cliente;
import org.inkasalud.persistence.ClienteRepository;
import org.inkasalud.usecase.ClienteUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClienteModel implements ClienteUseCase{

	@Autowired
	private ClienteRepository clienteRepository;
	
	@Override
	public Cliente Registrar(Cliente cliente) {
		return clienteRepository.save(cliente);
	}

	@Override
	public List<Cliente> Listar() {
		return clienteRepository.findAll();
	}

	@Override
	public Optional<Cliente> BuscarPorId(Long id) {
		return clienteRepository.findById(id);
	}

	@Override
	public void EliminarPorId(Long id) {
		if(!clienteRepository.existsById(id)) {
			 throw new RuntimeException("Cliente con ID " + id + " no encontrada para eliminar.");
		}
		clienteRepository.deleteById(id);
	}

	@Override
	public Cliente Actualizar(Long id, Cliente cliente) {
		 Optional<Cliente> optionalExistente = clienteRepository.findById(id); 

	        if (optionalExistente.isPresent()) {
	        	Cliente existente = optionalExistente.get();

	            existente.setNombre(cliente.getNombre());
	            existente.setApellido(cliente.getApellido());
	            existente.setDni(cliente.getDni());
	            existente.setTelefono(cliente.getTelefono());
	            existente.setDireccion(cliente.getDireccion());
	            existente.setEmail(cliente.getEmail());

	            return clienteRepository.save(existente);
	        } else {
	            throw new RuntimeException("Cliente con ID " + id + " no encontrado para actualizar.");
	     }
	}

	@Override
	public List<Cliente> BuscarPorDni(String dni) {
		return clienteRepository.findByDni(dni);
	}

}
