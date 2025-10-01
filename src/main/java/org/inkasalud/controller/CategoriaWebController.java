package org.inkasalud.controller;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Categoria;
import org.inkasalud.model.CategoriaModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller 
@RequestMapping("/web/categorias") 
public class CategoriaWebController {

    @Autowired 
    private CategoriaModel categoriaModel;

    @GetMapping("/lista")
    public String listarCategorias(Model model) {
        List<Categoria> categorias = categoriaModel.Listar();
        model.addAttribute("categorias", categorias); 
        return "categorias/lista_categorias"; 
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("categoria", new Categoria());
        model.addAttribute("accion", "Registrar");
        return "categorias/formulario_categorias"; 
    }

    @PostMapping("/guardar")
    public String registrarCategoria(@ModelAttribute Categoria categoria, RedirectAttributes redirectAttributes) {
        try {
            categoriaModel.Registrar(categoria); 
            redirectAttributes.addFlashAttribute("mensaje", "Categoría registrada exitosamente!"); 
        } catch (RuntimeException e) { 
            redirectAttributes.addFlashAttribute("error", "Error al registrar la categoría: " + e.getMessage()); 
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error inesperado al registrar la categoría."); 
            e.printStackTrace();
        }
        return "redirect:/web/categorias/lista"; 
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Categoria> categoria = categoriaModel.BuscarPorId(id); 
        if (categoria.isPresent()) {
            model.addAttribute("categoria", categoria.get());
            model.addAttribute("accion", "Actualizar");
            return "categorias/formulario_categorias"; 
        } else {
            redirectAttributes.addFlashAttribute("error", "Categoría con ID " + id + " no encontrada."); 
            return "redirect:/web/categorias/lista";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarCategoria(@PathVariable("id") Long id, @ModelAttribute Categoria categoria, RedirectAttributes redirectAttributes) {
        try {
            categoriaModel.Actualizar(id, categoria); 
            redirectAttributes.addFlashAttribute("mensaje", "Categoría actualizada exitosamente!"); 
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la categoría: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error inesperado al actualizar la categoría.");
            e.printStackTrace();
        }
        return "redirect:/web/categorias/lista"; 
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCategoria(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            categoriaModel.EliminarPorId(id); 
            redirectAttributes.addFlashAttribute("mensaje", "Categoría eliminada exitosamente!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la categoría: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error inesperado al eliminar la categoría.");
            e.printStackTrace();
        }
        return "redirect:/web/categorias/lista"; 
    }
}
