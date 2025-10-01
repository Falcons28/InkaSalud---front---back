package org.inkasalud.controller; // O un nuevo paquete como org.inkasalud.web

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    @GetMapping("/") 
    public String showIndexPage() {
        return "index"; 
    }
}