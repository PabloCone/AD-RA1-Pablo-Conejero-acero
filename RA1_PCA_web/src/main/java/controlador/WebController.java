package controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // Usar @Controller para devolver vistas (templates)
public class WebController {
    
    /**
     * Mapea la ruta raíz (http://localhost:8082/) para devolver el template "index.html".
     */
    @GetMapping("/")
    public String inicio() {
        return "index"; // Esto busca src/main/resources/templates/index.html
    }
}