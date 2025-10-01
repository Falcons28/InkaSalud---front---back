package org.inkasalud.persistence;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente , Long>{
	
	@Transactional
	public Cliente save(Cliente cliente);
	
	public List<Cliente> findAll();

	public Optional<Cliente> findById(Long id);
	
	@Transactional
	public void deleteById(Long id);
	
	public List<Cliente> findByDni(String dni);
}
