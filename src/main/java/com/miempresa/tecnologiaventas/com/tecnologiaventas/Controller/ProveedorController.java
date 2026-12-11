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

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.ContactoInfo;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Proveedor;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.ContactoInfoRepository;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.ProveedorRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProveedorController {

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private ContactoInfoRepository contactoRepository;

    @GetMapping("/CRUDs/ProveedorListar")
    public String listar(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<ContactoInfo> pagina = contactoRepository.findAllConProveedor(PageRequest.of(Math.max(0, page), 12));
        model.addAttribute("titulo", "Listado de Proveedores");
        model.addAttribute("activePage", "proveedores");
        model.addAttribute("contactos", pagina.getContent());
        model.addAttribute("page", pagina);
        return "CRUDs/ProveedorListar";
    }

    @GetMapping("/InicioSesion/ProveedorRegistrar")
    public String crear(Model model) {
        ContactoInfo contacto = new ContactoInfo();
        contacto.setProveedor(new Proveedor());

        model.addAttribute("titulo", "Registrar Proveedor");
        model.addAttribute("activePage", "proveedores");
        model.addAttribute("contacto", contacto);
        model.addAttribute("button", "Registrar Proveedor");
        return "InicioSesion/ProveedorRegistrar";
    }

    @PostMapping("/InicioSesion/ProveedorRegistrar")
    public String guardar(ContactoInfo contactoInfo, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Proveedor incoming = contactoInfo.getProveedor();
            Proveedor proveedor = (incoming != null && incoming.getId() != null)
                    ? proveedorRepository.findById(incoming.getId()).orElse(new Proveedor())
                    : new Proveedor();

            proveedor.setProveedorNombre(incoming.getProveedorNombre());
            proveedor.setEmail(incoming.getEmail());
            proveedor.setPassword(incoming.getPassword());

            proveedor = proveedorRepository.save(proveedor);
            contactoInfo.setProveedor(proveedor);
            contactoRepository.save(contactoInfo);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo guardar el proveedor (el correo puede estar duplicado).");
            return "redirect:/InicioSesion/ProveedorRegistrar";
        }

        if (session.getAttribute("usuarioRol") != null) {
            redirectAttributes.addFlashAttribute("success", "Proveedor guardado correctamente.");
            return "redirect:/CRUDs/ProveedorListar";
        }
        redirectAttributes.addFlashAttribute("success", "Proveedor registrado correctamente. Ya puedes iniciar sesión.");
        return "redirect:/";
    }

    @GetMapping("/InicioSesion/ProveedorRegistrar/{id}")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        if (id == null || id <= 0) {
            return "redirect:/CRUDs/ProveedorListar";
        }
        ContactoInfo contacto = contactoRepository.findById(id).orElse(null);
        if (contacto == null) {
            redirectAttributes.addFlashAttribute("error", "Proveedor no encontrado.");
            return "redirect:/CRUDs/ProveedorListar";
        }
        if (contacto.getProveedor() == null) {
            contacto.setProveedor(new Proveedor());
        }

        model.addAttribute("titulo", "Editar Proveedor");
        model.addAttribute("activePage", "proveedores");
        model.addAttribute("contacto", contacto);
        model.addAttribute("button", "Guardar Cambios");
        return "InicioSesion/ProveedorRegistrar";
    }

    @GetMapping("/CRUDs/eliminarProveedor/{id}")
    public String eliminar(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        if (id != null && id > 0) {
            try {
                ContactoInfo contacto = contactoRepository.findById(id).orElse(null);
                Long provId = (contacto != null && contacto.getProveedor() != null) ? contacto.getProveedor().getId() : null;
                contactoRepository.deleteById(id);
                if (provId != null) {
                    proveedorRepository.deleteById(provId);
                }
                redirectAttributes.addFlashAttribute("success", "Proveedor eliminado.");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el proveedor porque tiene productos asociados.");
            }
        }
        return "redirect:/CRUDs/ProveedorListar";
    }
}
