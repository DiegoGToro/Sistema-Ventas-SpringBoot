package com.miempresa.tecnologiaventas.com.tecnologiaventas.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Usuario;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/CRUDs/UsuarioListar")
    public String listar(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Usuario> pagina = usuarioRepository.findByRolUsuario((byte) 1, PageRequest.of(Math.max(0, page), 12));
        model.addAttribute("titulo", "Listado de Usuarios");
        model.addAttribute("activePage", "usuarios");
        model.addAttribute("usuarios", pagina.getContent());
        model.addAttribute("page", pagina);
        return "CRUDs/UsuarioListar";
    }

    @GetMapping("/InicioSesion/RegistrarUsuario")
    public String crear(Model model) {
        model.addAttribute("titulo", "Registrar Usuario");
        model.addAttribute("activePage", "usuarios");
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("button", "Registrar Usuario");
        return "InicioSesion/RegistrarUsuario";
    }

    @PostMapping("/InicioSesion/RegistrarUsuario")
    public String guardar(Usuario usuario, HttpSession session, RedirectAttributes redirectAttributes) {
        usuario.setRolUsuario((byte) 1);
        try {
            usuarioRepository.save(usuario);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo guardar el usuario (el correo puede estar duplicado).");
            return "redirect:/InicioSesion/RegistrarUsuario";
        }

        if (session.getAttribute("usuarioRol") != null) {
            redirectAttributes.addFlashAttribute("success", "Usuario guardado correctamente.");
            return "redirect:/CRUDs/UsuarioListar";
        }
        redirectAttributes.addFlashAttribute("success", "Cuenta creada correctamente. Ya puedes iniciar sesión.");
        return "redirect:/";
    }

    @GetMapping("/InicioSesion/RegistrarUsuario/{id}")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        if (id == null || id <= 0) {
            return "redirect:/CRUDs/UsuarioListar";
        }
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        if (usuario == null) {
            redirectAttributes.addFlashAttribute("error", "Usuario no encontrado.");
            return "redirect:/CRUDs/UsuarioListar";
        }

        model.addAttribute("titulo", "Editar Usuario");
        model.addAttribute("activePage", "usuarios");
        model.addAttribute("usuario", usuario);
        model.addAttribute("button", "Guardar Cambios");
        return "InicioSesion/RegistrarUsuario";
    }

    @GetMapping("/CRUDs/eliminarUsuario/{id}")
    public String eliminar(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        if (id != null && id > 0) {
            try {
                usuarioRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("success", "Usuario eliminado.");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el usuario porque tiene registros asociados.");
            }
        }
        return "redirect:/CRUDs/UsuarioListar";
    }
}
