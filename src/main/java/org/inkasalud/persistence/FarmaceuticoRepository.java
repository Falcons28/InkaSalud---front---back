package org.inkasalud.persistence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Farmaceutico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
public interface FarmaceuticoRepository extends JpaRepository<Farmaceutico , Long>{
	
	@Transactional
	public Farmaceutico save(Farmaceutico farmaceutico);
	
	public List<Farmaceutico> findAll();

	public Optional<Farmaceutico> findById(Long id);
	
	@Transactional
	public void deleteById(Long id);
	
	public List<Farmaceutico> getByEdad(Integer edad);	
	
	public List<Farmaceutico> findByFechaIngresoBetween(LocalDateTime inicio, LocalDateTime fin);
	
	public List<Farmaceutico> findByEstado(String estado);
}
