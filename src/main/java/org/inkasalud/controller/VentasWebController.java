package org.inkasalud.controller;

import org.inkasalud.entity.bean.Producto;
import org.inkasalud.entity.bean.Ventas;
import org.inkasalud.entity.dto.VentaRequestDTO;
import org.inkasalud.model.ClienteModel;
import org.inkasalud.model.FarmaceuticoModel;
import org.inkasalud.model.ProductoModel;
import org.inkasalud.usecase.VentasUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/web/ventas")
public class VentasWebController {

    @Autowired private VentasUseCase      ventasUseCase;
    @Autowired private ClienteModel       clienteModel;
    @Autowired private FarmaceuticoModel  farmaceuticoModel;
    @Autowired private ProductoModel      productoModel;

    @GetMapping("/lista")
    public String listarVentas(
            @RequestParam(value = "fechaDesde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(value = "fechaHasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(value = "minTotal", required = false) Double minTotal,
            @RequestParam(value = "maxTotal", required = false) Double maxTotal,
            Model model) {

        LocalDateTime desde = fechaDesde != null ? fechaDesde.atStartOfDay() : null;
        LocalDateTime hasta = fechaHasta != null ? fechaHasta.atTime(LocalTime.MAX) : null;

        List<Ventas> ventas = ventasUseCase.buscarVentas(desde, hasta, minTotal, maxTotal);

        model.addAttribute("ventas", ventas);
        model.addAttribute("totalGeneralVentas", ventasUseCase.calcularTotalGeneralVentas(ventas));
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute("minTotal",   minTotal);
        model.addAttribute("maxTotal",   maxTotal);
        return "ventas/lista_ventas";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("clientes",      clienteModel.Listar());
        model.addAttribute("farmaceuticos", farmaceuticoModel.Listar());
        return "ventas/formulario_ventas";
    }

    @GetMapping(path = "/productos/buscar", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Producto> buscarProductos(@RequestParam String query) {
        return productoModel.BuscarPorNombre(query).stream()
                .filter(p -> p.getStock() > 0)
                .collect(Collectors.toList());
    }

    @PostMapping(path = "/guardar-ajax",
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> registrarVentaAjax(@RequestBody @Validated VentaRequestDTO dto) {

        Ventas venta = ventasUseCase.registrar(dto);

        return Map.of(
            "mensaje",        "Venta registrada correctamente",
            "idVenta",        venta.getIdVenta(),
            "totalVenta",     venta.getTotal(),
            "urlComprobante", "/web/ventas/comprobante/" + venta.getIdVenta()
        );
    }

    @GetMapping("/comprobante/{id}")
    public String comprobante(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return ventasUseCase.buscarPorId(id).map(v -> {
            model.addAttribute("venta", v);
            return "ventas/comprobante_venta";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Venta no encontrada: " + id);
            return "redirect:/web/ventas/lista";
        });
    }

    @GetMapping("/detalles/{id}")
    public String detalles(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return ventasUseCase.buscarPorId(id).map(v -> {
            model.addAttribute("venta", v);
            return "ventas/detalles_venta";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Venta no encontrada: " + id);
            return "redirect:/web/ventas/lista";
        });
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        ventasUseCase.eliminarPorId(id);
        ra.addFlashAttribute("mensaje", "Venta eliminada correctamente");
        return "redirect:/web/ventas/lista";
    }

    @GetMapping("/reporte")
    public String reporte(
            @RequestParam(value="fechaDesde", required=false)
            @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(value="fechaHasta", required=false)
            @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(value="minTotal", required=false) Double minTotal,
            @RequestParam(value="maxTotal", required=false) Double maxTotal,
            Model model) {

        LocalDateTime d = fechaDesde!=null? fechaDesde.atStartOfDay():null;
        LocalDateTime h = fechaHasta!=null? fechaHasta.atTime(LocalTime.MAX):null;

        List<Ventas> ventas = ventasUseCase.buscarVentas(d,h,minTotal,maxTotal);
        model.addAttribute("ventas", ventas);
        model.addAttribute("totalGeneralVentas", ventasUseCase.calcularTotalGeneralVentas(ventas));
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute("minTotal", minTotal);
        model.addAttribute("maxTotal", maxTotal);
        return "ventas/reporte_ventas";
    }
}
