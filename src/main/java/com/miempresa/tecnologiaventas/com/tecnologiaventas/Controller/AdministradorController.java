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

@Controller
public class AdministradorController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/CRUDs/AdminListar")
    public String listar(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Usuario> pagina = usuarioRepository.findByRolUsuario((byte) 2, PageRequest.of(Math.max(0, page), 12));
        model.addAttribute("titulo", "Listado de Administradores");
        model.addAttribute("activePage", "admins");
        model.addAttribute("administradores", pagina.getContent());
        model.addAttribute("page", pagina);
        return "CRUDs/AdminListar";
    }

    @GetMapping("/CRUDs/AdminForm")
    public String crear(Model model) {
        Usuario admin = new Usuario();
        admin.setRolUsuario((byte) 2);

        model.addAttribute("titulo", "Registrar Administrador");
        model.addAttribute("activePage", "admins");
        model.addAttribute("administrador", admin);
        model.addAttribute("button", "Registrar Administrador");
        return "CRUDs/AdminForm";
    }

    @PostMapping("/CRUDs/AdminForm")
    public String guardar(Usuario admin, RedirectAttributes redirectAttributes) {
        admin.setRolUsuario((byte) 2);
        try {
            usuarioRepository.save(admin);
            redirectAttributes.addFlashAttribute("success", "Administrador guardado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo guardar el administrador (correo duplicado).");
            return "redirect:/CRUDs/AdminForm";
        }
        return "redirect:/CRUDs/AdminListar";
    }

    @GetMapping("/CRUDs/AdminForm/{id}")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        if (id == null || id <= 0) {
            return "redirect:/CRUDs/AdminListar";
        }
        Usuario admin = usuarioRepository.findById(id).orElse(null);
        if (admin == null) {
            redirectAttributes.addFlashAttribute("error", "Administrador no encontrado.");
            return "redirect:/CRUDs/AdminListar";
        }

        model.addAttribute("titulo", "Editar Administrador");
        model.addAttribute("activePage", "admins");
        model.addAttribute("administrador", admin);
        model.addAttribute("button", "Guardar Cambios");
        return "CRUDs/AdminForm";
    }

    @GetMapping("/CRUDs/eliminarAdministrador/{id}")
    public String eliminar(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        if (id != null && id > 0) {
            try {
                usuarioRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("success", "Administrador eliminado.");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el administrador.");
            }
        }
        return "redirect:/CRUDs/AdminListar";
    }
}
