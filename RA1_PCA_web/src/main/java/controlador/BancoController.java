package controlador;

import servicio.BancoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BancoController {
    
    @Autowired
    private BancoService bancoService;
    
    // 🏠 PÁGINA DE INICIO - Login o cuenta según estado
    @GetMapping("/")
    public String paginaInicio(Model model) {
        if (bancoService.existeCuenta()) {
            // Si ya hay cuenta creada, ir directamente a login
            return "login";
        } else {
            // Si no hay cuenta, ir a registro
            return "registro";
        }
    }
    
    // 🔐 PROCESAR LOGIN (solo si ya existe cuenta)
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String dni,
                               @RequestParam String password,
                               RedirectAttributes redirectAttributes) {
        if (bancoService.login(dni, password)) {
            redirectAttributes.addFlashAttribute("mensaje", "✅ Login exitoso");
            return "redirect:/cuenta";
        } else {
            redirectAttributes.addFlashAttribute("error", "❌ DNI incorrecto");
            return "redirect:/";
        }
    }
    
    // 📝 PROCESAR REGISTRO (crear primera cuenta)
    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam String dni,
                                  @RequestParam String password,
                                  @RequestParam String nombre,
                                  @RequestParam String apellidos,
                                  RedirectAttributes redirectAttributes) {
        if (bancoService.registrarUsuario(dni, password, nombre, apellidos)) {
            redirectAttributes.addFlashAttribute("mensaje", "✅ Cuenta creada correctamente. Ahora puedes iniciar sesión.");
            return "redirect:/";
        } else {
            redirectAttributes.addFlashAttribute("error", "❌ Ya existe una cuenta en el sistema");
            return "redirect:/registro";
        }
    }
    
    // 💰 PÁGINA DE CUENTA (requiere que exista cuenta)
    @GetMapping("/cuenta")
    public String mostrarCuenta(Model model, RedirectAttributes redirectAttributes) {
        if (!bancoService.existeCuenta()) {
            redirectAttributes.addFlashAttribute("error", "❌ No hay cuenta registrada");
            return "redirect:/";
        }
        
        if (!bancoService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("error", "🔐 Debes iniciar sesión primero");
            return "redirect:/";
        }
        
        model.addAttribute("cuenta", bancoService.getCuenta());
        return "cuenta";
    }
    
    // 💵 INGRESAR DINERO
    @PostMapping("/ingresar")
    public String ingresarDinero(@RequestParam double cantidad, 
                                @RequestParam String descripcion,
                                RedirectAttributes redirectAttributes) {
        if (!bancoService.isLoggedIn()) {
            return "redirect:/";
        }
        
        if (bancoService.ingresarDinero(cantidad, descripcion)) {
            redirectAttributes.addFlashAttribute("mensaje", "✅ Ingreso realizado: " + cantidad + "€");
        } else {
            redirectAttributes.addFlashAttribute("error", "❌ Error: Cantidad no válida");
        }
        return "redirect:/cuenta";
    }
    
    // 💸 RETIRAR DINERO
    @PostMapping("/retirar")
    public String retirarDinero(@RequestParam double cantidad, 
                               @RequestParam String descripcion,
                               RedirectAttributes redirectAttributes) {
        if (!bancoService.isLoggedIn()) {
            return "redirect:/";
        }
        
        if (bancoService.retirarDinero(cantidad, descripcion)) {
            redirectAttributes.addFlashAttribute("mensaje", "✅ Retirada realizada: " + cantidad + "€");
        } else {
            redirectAttributes.addFlashAttribute("error", "❌ Error: Saldo insuficiente");
        }
        return "redirect:/cuenta";
    }
    
    // 🚪 CERRAR SESIÓN
    @PostMapping("/logout")
    public String logout(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("mensaje", "👋 Sesión cerrada");
        return "redirect:/";
    }
}