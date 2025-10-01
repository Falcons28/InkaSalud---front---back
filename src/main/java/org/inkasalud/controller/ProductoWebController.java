package org.inkasalud.controller;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Categoria;
import org.inkasalud.entity.bean.Producto;
import org.inkasalud.model.CategoriaModel;
import org.inkasalud.model.ProductoModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/productos")
public class ProductoWebController {

    @Autowired
    private ProductoModel productoModel;

    @Autowired
    private CategoriaModel categoriaModel;

    @GetMapping("/lista")
    public String listarProductos(
            Model model,
            @RequestParam(value = "nombreContiene", required = false) String nombreContiene,
            @RequestParam(value = "stockMenorQue", required = false) Integer stockMenorQue,
            @RequestParam(value = "minPrecio", required = false) Double minPrecio,
            @RequestParam(value = "maxPrecio", required = false) Double maxPrecio,
            @RequestParam(value = "nombreExacto", required = false) String nombreExacto) {

        List<Producto> productos;

        model.addAttribute("nombreContiene", nombreContiene);
        model.addAttribute("stockMenorQue", stockMenorQue);
        model.addAttribute("minPrecio", minPrecio);
        model.addAttribute("maxPrecio", maxPrecio);
        model.addAttribute("nombreExacto", nombreExacto);


        if (nombreContiene != null && !nombreContiene.isEmpty()) {
            productos = productoModel.BuscarPorNombre(nombreContiene);
        } else if (stockMenorQue != null) {
            productos = productoModel.BuscarPorStockMenorQue(stockMenorQue);
        } else if (minPrecio != null && maxPrecio != null) {
            productos = productoModel.BuscarPorPrecioEntre(minPrecio, maxPrecio);
        } else if (nombreExacto != null && !nombreExacto.isEmpty()) {
            Optional<Producto> productoExacto = productoModel.BuscarPorNombreExacto(nombreExacto);
            productos = productoExacto.map(List::of).orElseGet(List::of);
        } else {
            productos = productoModel.Listar();
        }

        model.addAttribute("productos", productos);
        return "productos/lista_productos";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("accion", "Registrar");
        List<Categoria> categorias = categoriaModel.Listar();
        model.addAttribute("categorias", categorias);
        return "productos/formulario_productos";
    }

    @PostMapping("/guardar")
    public String registrarProducto(
            @ModelAttribute Producto producto,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            @RequestParam(value = "idCategoria", required = false) Long idCategoria,
            RedirectAttributes redirectAttributes) {
        try {
            productoModel.Registrar(producto, imagenFile, idCategoria);
            redirectAttributes.addFlashAttribute("mensaje", "Producto registrado exitosamente!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar el producto: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/web/productos/lista";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Producto> producto = productoModel.BuscarPorId(id);
        if (producto.isPresent()) {
            model.addAttribute("producto", producto.get());
            model.addAttribute("accion", "Actualizar");
            List<Categoria> categorias = categoriaModel.Listar();
            model.addAttribute("categorias", categorias);
            return "productos/formulario_productos";
        } else {
            redirectAttributes.addFlashAttribute("error", "Producto con ID " + id + " no encontrado.");
            return "redirect:/web/productos/lista";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarProducto(
            @PathVariable("id") Long id,
            @ModelAttribute Producto producto,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            @RequestParam(value = "idCategoria", required = false) Long idCategoria,
            RedirectAttributes redirectAttributes) {
        try {
            productoModel.Actualizar(id, producto, imagenFile, idCategoria);
            redirectAttributes.addFlashAttribute("mensaje", "Producto actualizado exitosamente!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el producto: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/web/productos/lista";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            productoModel.EliminarPorId(id);
            redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado exitosamente!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el producto: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/web/productos/lista";
    }

    @GetMapping("/detalles/{id}")
    public String mostrarDetallesProducto(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Producto> producto = productoModel.BuscarPorId(id);
        if (producto.isPresent()) {
            model.addAttribute("producto", producto.get());
            return "productos/detalles_producto";
        } else {
            redirectAttributes.addFlashAttribute("error", "Producto con ID " + id + " no encontrado para ver detalles.");
            return "redirect:/web/productos/lista";
        }
    }
    
    @GetMapping("/reporte")
    public String generarReporteProductos(
            @RequestParam(name = "nombreContiene", required = false) String nombreContiene,
            @RequestParam(name = "nombreExacto", required = false) String nombreExacto,
            @RequestParam(name = "stockMenorQue", required = false) Integer stockMenorQue,
            @RequestParam(name = "minPrecio", required = false) Double minPrecio,
            @RequestParam(name = "maxPrecio", required = false) Double maxPrecio,
            Model model) {

        List<Producto> productosReporte;

        if (nombreContiene != null && !nombreContiene.isEmpty()) {
            productosReporte = productoModel.BuscarPorNombre(nombreContiene);
        } else if (nombreExacto != null && !nombreExacto.isEmpty()) {
            productosReporte = productoModel.BuscarPorNombreExacto(nombreExacto).map(List::of).orElse(List.of());
        } else if (stockMenorQue != null) {
            productosReporte = productoModel.BuscarPorStockMenorQue(stockMenorQue);
        } else if (minPrecio != null && maxPrecio != null) {
            productosReporte = productoModel.BuscarPorPrecioEntre(minPrecio, maxPrecio);
        } else {
            productosReporte = productoModel.Listar();
        }

        model.addAttribute("productos", productosReporte);
        model.addAttribute("nombreContiene", nombreContiene);
        model.addAttribute("nombreExacto", nombreExacto);
        model.addAttribute("stockMenorQue", stockMenorQue);
        model.addAttribute("minPrecio", minPrecio);
        model.addAttribute("maxPrecio", maxPrecio);


        return "productos/reporte_productos"; 
    }
}
