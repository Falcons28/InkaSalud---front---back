package org.inkasalud.model;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Categoria;
import org.inkasalud.entity.bean.Producto;
import org.inkasalud.persistence.ProductoRepository;
import org.inkasalud.usecase.ProductoUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.inkasalud.persistence.DetalleVentaRepository; // Importar DetalleVentaRepository
import org.inkasalud.entity.bean.DetalleVenta; // Importar DetalleVenta

@Service
public class ProductoModel implements ProductoUseCase {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaModel categoriaModel;

    @Autowired
    private ArchivoModel archivoModel;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;


    public Producto Registrar(Producto producto, MultipartFile imagenFile, Long idCategoria) throws IOException {
        if (idCategoria != null) {
            Optional<Categoria> categoriaOptional = categoriaModel.BuscarPorId(idCategoria);
            categoriaOptional.ifPresent(producto::setCategoria);
        } else {
            producto.setCategoria(null);
        }

        if (imagenFile != null && !imagenFile.isEmpty()) {
            String rutaImagen = archivoModel.saveFile(imagenFile);
            producto.setRutaImagen(rutaImagen);
        } else {
            producto.setRutaImagen(null);
        }

        return productoRepository.save(producto);
    }

    @Override
    public List<Producto> Listar() {
        List<Producto> productos = productoRepository.findAll();
        productos.forEach(p -> {
            if (p.getCategoria() != null) {
                p.getCategoria().getNombre(); 
            }
        });
        return productos;
    }

    @Override
    @Transactional 
    public Optional<Producto> BuscarPorId(Long id) {
        Optional<Producto> productoOptional = productoRepository.findById(id);
        productoOptional.ifPresent(p -> {
            if (p.getCategoria() != null) {
                p.getCategoria().getNombre();
            }
        });
        return productoOptional;
    }

    @Override
    @Transactional 
    public void EliminarPorId(Long id) {
        Optional<Producto> productoOptional = productoRepository.findById(id);
        if (productoOptional.isEmpty()) {
            throw new RuntimeException("Producto con ID " + id + " no encontrado para eliminar.");
        }
        Producto producto = productoOptional.get();

        List<DetalleVenta> detallesAsociados = detalleVentaRepository.findByProductoIdProducto(id);
        if (!detallesAsociados.isEmpty()) {
            detalleVentaRepository.deleteAll(detallesAsociados);
        }

        if (producto.getRutaImagen() != null && !producto.getRutaImagen().isEmpty()) {
            archivoModel.deleteFile(producto.getRutaImagen());
        }

        productoRepository.deleteById(id);
    }

    @Transactional 
    public Producto Actualizar(Long id, Producto producto, MultipartFile imagenFile, Long idCategoria) throws IOException {
        Optional<Producto> optionalExistente = productoRepository.findById(id);

        if (optionalExistente.isPresent()) {
            Producto existente = optionalExistente.get();

            if (idCategoria != null) {
                Optional<Categoria> categoriaOptional = categoriaModel.BuscarPorId(idCategoria);
                if (categoriaOptional.isPresent()) {
                    existente.setCategoria(categoriaOptional.get());
                } else {
                    throw new RuntimeException("Categoría con ID " + idCategoria + " no encontrada.");
                }
            } else {
                existente.setCategoria(null); 
            }

            if (imagenFile != null && !imagenFile.isEmpty()) {
                if (existente.getRutaImagen() != null && !existente.getRutaImagen().isEmpty()) {
                	archivoModel.deleteFile(existente.getRutaImagen());
                }
                String nuevaRutaImagen = archivoModel.saveFile(imagenFile);
                existente.setRutaImagen(nuevaRutaImagen);
            }


            existente.setNombre(producto.getNombre());
            existente.setDescripcion(producto.getDescripcion());
            existente.setPrecio(producto.getPrecio());
            existente.setStock(producto.getStock());
            existente.setFechaVencimiento(producto.getFechaVencimiento());

            return productoRepository.save(existente);
        } else {
            throw new RuntimeException("Producto con ID " + id + " no encontrado para actualizar.");
        }
    }

    @Override
    public List<Producto> BuscarPorNombre(String nombre) {
        List<Producto> productos = productoRepository.findByNombreContainingIgnoreCase(nombre);
        productos.forEach(p -> {
            if (p.getCategoria() != null) {
                p.getCategoria().getNombre();
            }
        });
        return productos;
    }

    @Override
    public List<Producto> BuscarPorStockMenorQue(Integer cantidad) {
        List<Producto> productos = productoRepository.findByStockLessThan(cantidad);
        productos.forEach(p -> {
            if (p.getCategoria() != null) {
                p.getCategoria().getNombre();
            }
        });
        return productos;
    }

    @Override
    public List<Producto> BuscarPorPrecioEntre(Double minPrecio, Double maxPrecio) {
        List<Producto> productos = productoRepository.findByPrecioBetween(minPrecio, maxPrecio);
        productos.forEach(p -> {
            if (p.getCategoria() != null) {
                p.getCategoria().getNombre();
            }
        });
        return productos;
    }

    @Override
    @Transactional 
    public Optional<Producto> BuscarPorNombreExacto(String nombre) {
        Producto producto = productoRepository.findByNombre(nombre);
        Optional<Producto> optionalProducto = Optional.ofNullable(producto);
        optionalProducto.ifPresent(p -> {
            if (p.getCategoria() != null) {
                p.getCategoria().getNombre();
            }
        });
        return optionalProducto;
    }
}
