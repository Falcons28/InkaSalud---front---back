package org.inkasalud.usecase;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Farmaceutico;
import org.springframework.stereotype.Component;

@Component
public interface FarmaceuticoUseCase {
	
	public Farmaceutico Registrar(Farmaceutico farmaceutico);

	public List<Farmaceutico> Listar();
	
	public Farmaceutico Actualizar(Long id , Farmaceutico farmaceutico);

	public Optional<Farmaceutico> BuscarPorId(Long id);

	public void EliminarPorId(Long id);
    
	public List<Farmaceutico> BuscarPorEdad(Integer edad);
	
	public List<Farmaceutico> BuscarPorIngreso(String fechaInicio, String fechaFin);
	
	public List<Farmaceutico> BuscarPorEstado(String estado);
	
	public List<Farmaceutico> BuscarFarmaceuticos(Integer edad, String estado, String desde, String hasta);
}
