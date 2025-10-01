package org.inkasalud.model;

import org.inkasalud.entity.bean.Cliente;
import org.inkasalud.entity.bean.Farmaceutico;
import org.inkasalud.entity.bean.DetalleVenta;
import org.inkasalud.entity.bean.Producto;
import org.inkasalud.entity.bean.Ventas;
import org.inkasalud.entity.dto.DetalleVentaRequestDTO;
import org.inkasalud.entity.dto.VentaRequestDTO; 
import org.inkasalud.persistence.ClienteRepository; 
import org.inkasalud.persistence.DetalleVentaRepository; 
import org.inkasalud.persistence.FarmaceuticoRepository; 
import org.inkasalud.persistence.ProductoRepository;
import org.inkasalud.persistence.VentasRepository; 
import org.inkasalud.usecase.VentasUseCase; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VentasModel implements VentasUseCase {

	@Autowired private VentasRepository ventasRepository;
    @Autowired private DetalleVentaRepository detalleVentaRepository;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private FarmaceuticoRepository farmaceuticoRepository;

    @Override
    public Ventas registrar(VentaRequestDTO dto) {

        Cliente cliente = clienteRepository.findById(dto.getIdCliente())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado: " + dto.getIdCliente()));

        Farmaceutico farmaceutico = farmaceuticoRepository.findById(dto.getIdFarmaceutico())
                .orElseThrow(() -> new IllegalArgumentException("Farmacéutico no encontrado: " + dto.getIdFarmaceutico()));

        List<DetalleVenta> detalles = new ArrayList<>();
        double total = 0;

        for (DetalleVentaRequestDTO d : dto.getDetalles()) {

            Producto producto = productoRepository.findById(d.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + d.getIdProducto()));

            if (producto.getStock() < d.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre());
            }

            DetalleVenta det = DetalleVenta.builder()
                    .producto(producto)
                    .cantidad(d.getCantidad())
                    .precioUnitario(producto.getPrecio())
                    .subtotal(producto.getPrecio() * d.getCantidad())
                    .build();

            detalles.add(det);
            producto.setStock(producto.getStock() - d.getCantidad());
            productoRepository.save(producto);
            total += det.getSubtotal();
        }


        Ventas venta = Ventas.builder()
                .cliente(cliente)
                .farmaceutico(farmaceutico)
                .fechaVenta(LocalDateTime.now())
                .detalles(detalles)
                .total(total)
                .build();

        detalles.forEach(det -> det.setVenta(venta));
        return ventasRepository.save(venta);
    }


    @Override 
    @Transactional(readOnly = true)
    public List<Ventas> listar() { return ventasRepository.findAll(); }

    @Override 
    @Transactional(readOnly = true)
    public Optional<Ventas> buscarPorId(Long id) { return ventasRepository.findById(id); }

    @Override
    public void eliminarPorId(Long id) {
        Ventas venta = ventasRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada: " + id));

        venta.getDetalles().forEach(det -> {
            Producto p = det.getProducto();
            p.setStock(p.getStock() + det.getCantidad());
            productoRepository.save(p);
        });

        ventasRepository.delete(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Ventas> buscarVentas(LocalDateTime desde, LocalDateTime hasta, Double minTotal, Double maxTotal) {
        return ventasRepository.findByFilters(desde, hasta, minTotal, maxTotal);
    }

    @Override 
    @Transactional(readOnly = true)
    public List<DetalleVenta> obtenerDetallesPorVentaId(Long idVenta) {
        return detalleVentaRepository.findByVentaIdVenta(idVenta);
    }

    @Override
    public double calcularTotalGeneralVentas(List<Ventas> ventas) {
        return ventas.stream().mapToDouble(Ventas::getTotal).sum();
    }
}