package org.inkasalud.controller;

import java.util.List;
import java.util.Optional;

import org.inkasalud.entity.bean.Usuario;
import org.inkasalud.entity.dto.UsuarioRequestDTO;
import org.inkasalud.model.UsuarioModel;
import org.inkasalud.persistence.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;


@Controller
public class UsuarioController {
	  @Autowired
	    private UsuarioModel usuarioService;

	    /* ---------- pantalla de login ---------- */
	    @GetMapping("/login")
	    public String mostrarLogin(Model model) {
	        model.addAttribute("usuario", new Usuario());
	        return "usuarios/login";
	    }

	    /* ---------- procesamiento del login ---------- */
	    @PostMapping("/login")
	    public String login(@ModelAttribute("usuario") Usuario usuario,
	                        HttpSession session,
	                        Model model) {

	        Optional<Usuario> usuarioOpt =
	                usuarioService.login(usuario.getUsername(), usuario.getPassword());

	        if (usuarioOpt.isPresent()) {
	            session.setAttribute("usuarioLogueado", usuarioOpt.get());
	            return "redirect:/index";          // coincide con el mapping de abajo
	        } else {
	            model.addAttribute("error", "Usuario o contraseña incorrectos");
	            return "usuarios/login";
	        }
	    }

	    /* ---------- cerrar sesión ---------- */
	    @PostMapping("/logout")
	    public String logout(HttpSession session) {
	        session.invalidate();          // borra los datos de la sesión
	        return "redirect:/login";      // vuelve al login
	    }


	    /* ---------- página principal ---------- */
	    @GetMapping("/index")
	    public String mostrarIndex() {
	        return "index";      // apunta a src/main/resources/templates/index.html
	    }

}
