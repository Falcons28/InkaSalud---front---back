package org.inkasalud.model;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Categoria;
import org.inkasalud.persistence.CategoriaRepository;
import org.inkasalud.usecase.CategoriaUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service 
public class CategoriaModel implements CategoriaUseCase {

    @Autowired 
    private CategoriaRepository categoriaRepository;

    @Override
    public Categoria Registrar(Categoria categoria) {
        if (categoriaRepository.findByNombre(categoria.getNombre()) != null) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + categoria.getNombre());
        }
        return categoriaRepository.save(categoria);
    }

    @Override
    public List<Categoria> Listar() {
        return categoriaRepository.findAll();
    }

    @Override
    public Optional<Categoria> BuscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    @Override
    public void EliminarPorId(Long id) {
        Optional<Categoria> categoriaOptional = categoriaRepository.findById(id);
        if (categoriaOptional.isEmpty()) {
            throw new RuntimeException("Categoría con ID " + id + " no encontrada para eliminar.");
        }
        Categoria categoria = categoriaOptional.get();
        if (categoria.getProductos() != null && !categoria.getProductos().isEmpty()) {
            throw new RuntimeException("No se puede eliminar la categoría '" + categoria.getNombre() + "' porque tiene productos asociados. Primero desasocie o elimine los productos.");
        }
        categoriaRepository.deleteById(id);
    }

    @Override
    public Categoria Actualizar(Long id, Categoria categoria) {
        Optional<Categoria> optionalExistente = categoriaRepository.findById(id);

        if (optionalExistente.isPresent()) {
            Categoria existente = optionalExistente.get();
            Categoria categoriaConMismoNombre = categoriaRepository.findByNombre(categoria.getNombre());
            if (categoriaConMismoNombre != null && !categoriaConMismoNombre.getIdCategoria().equals(id)) {
                throw new RuntimeException("Ya existe otra categoría con el nombre: " + categoria.getNombre());
            }

            existente.setNombre(categoria.getNombre());
            existente.setDescripcion(categoria.getDescripcion());
            return categoriaRepository.save(existente);
        } else {
            throw new RuntimeException("Categoría con ID " + id + " no encontrada para actualizar.");
        }
    }

    @Override
    public Optional<Categoria> BuscarPorNombreExacto(String nombre) {
        return Optional.ofNullable(categoriaRepository.findByNombre(nombre));
    }
}
