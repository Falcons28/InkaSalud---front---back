package org.inkasalud.controller;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Cliente;
import org.inkasalud.usecase.ClienteUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; 

@Controller
@RequestMapping("/web/clientes") 
public class ClienteWebController {

    @Autowired
    private ClienteUseCase clienteUseCase;

    @GetMapping("/lista")
    public String listarClientes(Model model) {
        List<Cliente> clientes = clienteUseCase.Listar();
        model.addAttribute("clientes", clientes);
        return "clientes/lista_clientes"; 
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("cliente", new Cliente()); 
        return "clientes/formulario_clientes"; 
    }

    @PostMapping("/guardar")
    public String guardarCliente(Cliente cliente) {
        clienteUseCase.Registrar(cliente);
        return "redirect:/web/clientes/lista";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Optional<Cliente> optionalCliente = clienteUseCase.BuscarPorId(id);
        if (optionalCliente.isPresent()) {
            model.addAttribute("cliente", optionalCliente.get());
        } else {
            return "redirect:/web/clientes/lista?error=notfound_edit";
        }
        return "clientes/formulario_clientes";
    }

    @PostMapping("/actualizar")
    public String actualizarCliente(Cliente cliente) {
        try {
            clienteUseCase.Actualizar(cliente.getIdCliente(), cliente); 
        } catch (RuntimeException e) {
            return "redirect:/web/clientes/lista?error=notfound_update";
        }
        return "redirect:/web/clientes/lista";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCliente(@PathVariable Long id) {
        try {
            clienteUseCase.EliminarPorId(id);
        } catch (RuntimeException e) {
            return "redirect:/web/clientes/lista?error=notfound_delete";
        }
        return "redirect:/web/clientes/lista";
    }

    @PostMapping("/buscarPorDni")
    public String buscarPorDni(@RequestParam(required = false) String dni, Model model) {
    	List<Cliente> clientes = clienteUseCase.BuscarPorDni(dni); 
        model.addAttribute("clientes", clientes);
        return "clientes/lista_clientes";
    }
}