package org.inkasalud.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Farmaceutico;
import org.inkasalud.persistence.FarmaceuticoRepository;
import org.inkasalud.usecase.FarmaceuticoUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FarmaceuticoModel implements FarmaceuticoUseCase{
	
	@Autowired
	private FarmaceuticoRepository farmaceuticoRepository;
	
	@Override
	public Farmaceutico Registrar(Farmaceutico farmaceutico) {
		return farmaceuticoRepository.save(farmaceutico);
	}

	@Override
	public List<Farmaceutico> Listar() {
		 return farmaceuticoRepository.findAll();
	}
	
	@Override
	public Farmaceutico Actualizar(Long id, Farmaceutico farmaceutico) {
        Optional<Farmaceutico> optionalExistente = farmaceuticoRepository.findById(id); 

        if (optionalExistente.isPresent()) {
            Farmaceutico existente = optionalExistente.get();

            existente.setNombre(farmaceutico.getNombre());
            existente.setApellido(farmaceutico.getApellido());
            existente.setEdad(farmaceutico.getEdad());
            existente.setEstado(farmaceutico.getEstado());

            return farmaceuticoRepository.save(existente);
        } else {
            throw new RuntimeException("Farmacéutico con ID " + id + " no encontrado para actualizar.");
        }
	}

	@Override
	public Optional<Farmaceutico> BuscarPorId(Long id) {
        return farmaceuticoRepository.findById(id);
	}

	@Override
	public void EliminarPorId(Long id) {
		if(!farmaceuticoRepository.existsById(id)) {
			 throw new RuntimeException("Farmaceutico con ID " + id + " no encontrada para eliminar.");
		}
		farmaceuticoRepository.deleteById(id);
	}

	@Override
	public List<Farmaceutico> BuscarPorEdad(Integer edad) {
		return farmaceuticoRepository.getByEdad(edad);
	}

	@Override
	public List<Farmaceutico> BuscarPorIngreso(String  desde, String  hasta) {
		LocalDate fechaDesde = LocalDate.parse(desde);
        LocalDate fechaHasta = LocalDate.parse(hasta);

        LocalDateTime inicio = fechaDesde.atStartOfDay();
        LocalDateTime fin = fechaHasta.atTime(LocalTime.MAX);

        return farmaceuticoRepository.findByFechaIngresoBetween(inicio, fin);
	}

	@Override
	public List<Farmaceutico> BuscarPorEstado(String estado) {
		return farmaceuticoRepository.findByEstado(estado);
	}

	@Override
	public List<Farmaceutico> BuscarFarmaceuticos(Integer edad, String estado, String desde, String hasta) {
		if (edad != null) {
			return BuscarPorEdad(edad); 
		} else if (estado != null && !estado.isEmpty()) {
			return BuscarPorEstado(estado); 
		} else if (desde != null && !desde.isEmpty() && hasta != null && !hasta.isEmpty()) {
			return BuscarPorIngreso(desde, hasta); 
		} else {
			return Listar();
		}
	}

	
	
	
}
