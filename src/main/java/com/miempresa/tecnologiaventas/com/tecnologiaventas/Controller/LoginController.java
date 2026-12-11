package com.miempresa.tecnologiaventas.com.tecnologiaventas.Controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Proveedor;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Usuario;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.ProveedorRepository;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @GetMapping({ "/", "/Login" })
    public String mostrarLogin(Model model, HttpSession session) {
        if (session.getAttribute("usuarioRol") != null) {
            return "redirect:/General/Inicio";
        }
        model.addAttribute("usuario", new Usuario());
        return "InicioSesion/Login";
    }

    @PostMapping("/Login")
    public String validar(Usuario credenciales, HttpSession session, RedirectAttributes redirectAttributes) {
        String email = credenciales.getEmail() != null ? credenciales.getEmail().trim() : "";
        String password = credenciales.getPassword() != null ? credenciales.getPassword() : "";

        if (email.isEmpty() || password.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Ingresa tu correo electrónico y contraseña.");
            return "redirect:/";
        }

        // 1) Consulta indexada directa por correo en usuarios (incluye ADMIN rol=2 y USUARIO rol=1)
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmailIgnoreCase(email);
        if (usuarioOpt.isPresent()) {
            Usuario u = usuarioOpt.get();
            if (password.equals(u.getPassword())) {
                session.setAttribute("usuarioActual", u);
                session.setAttribute("usuarioNombre", u.getNombre() + " " + u.getApellido());
                session.setAttribute("usuarioEmail", u.getEmail());
                session.setAttribute("usuarioRol", u.getRolUsuario() == 2 ? "ADMIN" : "USUARIO");
                return "redirect:/General/Inicio";
            }
            redirectAttributes.addFlashAttribute("error", "Credenciales incorrectas. Verifica tu correo y contraseña.");
            return "redirect:/";
        }

        // 2) Consulta indexada directa por correo en proveedores
        Optional<Proveedor> provOpt = proveedorRepository.findByEmailIgnoreCase(email);
        if (provOpt.isPresent()) {
            Proveedor p = provOpt.get();
            if (password.equals(p.getPassword())) {
                session.setAttribute("proveedorActual", p);
                session.setAttribute("usuarioNombre", p.getProveedorNombre());
                session.setAttribute("usuarioEmail", p.getEmail());
                session.setAttribute("usuarioRol", "PROVEEDOR");
                return "redirect:/General/Inicio";
            }
        }

        redirectAttributes.addFlashAttribute("error", "Credenciales incorrectas. Verifica tu correo y contraseña.");
        return "redirect:/";
    }

    @GetMapping("/Logout")
    public String cerrarSesion(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Sesión cerrada correctamente.");
        return "redirect:/";
    }
}
