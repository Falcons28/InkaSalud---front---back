package org.inkasalud.controller;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Farmaceutico;
import org.inkasalud.usecase.FarmaceuticoUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Importar para mensajes flash

@Controller
@RequestMapping("/web/farmaceuticos")
public class FarmaceuticoWebController {

    @Autowired
    private FarmaceuticoUseCase farmaceuticoUseCase;

    @GetMapping("/lista")
    public String listarFarmaceuticos(
            Model model,
            @RequestParam(value = "edad", required = false) Integer edad,
            @RequestParam(value = "estado", required = false) String estado,
            @RequestParam(value = "desde", required = false) String desde,
            @RequestParam(value = "hasta", required = false) String hasta) { 

        model.addAttribute("edad", edad);
        model.addAttribute("estado", estado);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);

        List<Farmaceutico> farmaceuticos = farmaceuticoUseCase.BuscarFarmaceuticos(edad, estado, desde, hasta);
        
//        if (edad != null) {
//            farmaceuticos = farmaceuticoUseCase.BuscarPorEdad(edad);
//        } else if (estado != null && !estado.isEmpty()) {
//            farmaceuticos = farmaceuticoUseCase.BuscarPorEstado(estado);
//        } else if (desde != null && !desde.isEmpty() && hasta != null && !hasta.isEmpty()) {
//            farmaceuticos = farmaceuticoUseCase.BuscarPorIngreso(desde, hasta);
//        } else {
//            farmaceuticos = farmaceuticoUseCase.Listar();
//        }

        model.addAttribute("farmaceuticos", farmaceuticos);
        return "farmaceuticos/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("farmaceutico", new Farmaceutico());
        return "farmaceuticos/formulario";
    }

    @PostMapping("/guardar")
    public String guardarFarmaceutico(Farmaceutico farmaceutico, RedirectAttributes redirectAttributes) {
        try {
            farmaceuticoUseCase.Registrar(farmaceutico);
            redirectAttributes.addFlashAttribute("mensaje", "Farmacéutico registrado exitosamente!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar farmacéutico: " + e.getMessage());
        }
        return "redirect:/web/farmaceuticos/lista";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Farmaceutico> optionalFarmaceutico = farmaceuticoUseCase.BuscarPorId(id);
        if (optionalFarmaceutico.isPresent()) {
            model.addAttribute("farmaceutico", optionalFarmaceutico.get());
        } else {
            redirectAttributes.addFlashAttribute("error", "Farmacéutico con ID " + id + " no encontrado para editar.");
            return "redirect:/web/farmaceuticos/lista";
        }
        return "farmaceuticos/formulario";
    }

    @PostMapping("/actualizar")
    public String actualizarFarmaceutico(Farmaceutico farmaceutico, RedirectAttributes redirectAttributes) {
        try {
            farmaceuticoUseCase.Actualizar(farmaceutico.getIdFarmaceutico(), farmaceutico);
            redirectAttributes.addFlashAttribute("mensaje", "Farmacéutico actualizado exitosamente!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar farmacéutico: " + e.getMessage());
        }
        return "redirect:/web/farmaceuticos/lista";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarFarmaceutico(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            farmaceuticoUseCase.EliminarPorId(id);
            redirectAttributes.addFlashAttribute("mensaje", "Farmacéutico eliminado exitosamente!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar farmacéutico: " + e.getMessage());
        }
        return "redirect:/web/farmaceuticos/lista";
    }
}
