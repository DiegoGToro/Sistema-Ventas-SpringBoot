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

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Proveedor;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.ProveedorRepository;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Service.ProductoService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProductoController {

    private static final int PAGE_SIZE = 12;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProveedorRepository proveedorRepository;

    private boolean esProveedor(HttpSession session) {
        return "PROVEEDOR".equals(session.getAttribute("usuarioRol"));
    }

    private Proveedor getProveedorActual(HttpSession session) {
        Object obj = session.getAttribute("proveedorActual");
        return (obj instanceof Proveedor p) ? p : null;
    }

    @GetMapping("/CRUDs/ProductoListar")
    public String listar(
            @RequestParam(defaultValue = "0") int page,
            Model model,
            HttpSession session) {
        int safePage = Math.max(0, page);
        String rol = String.valueOf(session.getAttribute("usuarioRol"));
        Page<Producto> pagina;

        if ("PROVEEDOR".equals(rol) && getProveedorActual(session) != null) {
            pagina = productoService.findPageByProveedor(getProveedorActual(session).getId(), PageRequest.of(safePage, PAGE_SIZE));
            model.addAttribute("titulo", "Mis Productos");
        } else {
            pagina = productoService.findPage(PageRequest.of(safePage, PAGE_SIZE));
            model.addAttribute("titulo", "USUARIO".equals(rol) ? "Catálogo de Productos" : "Inventario de Productos");
        }

        model.addAttribute("activePage", "productos");
        model.addAttribute("productos", pagina.getContent());
        model.addAttribute("page", pagina);
        return "CRUDs/ProductoListar";
    }

    @GetMapping("/CRUDs/ProductoForm")
    public String crear(Model model, HttpSession session) {
        model.addAttribute("titulo", "Registrar Producto");
        model.addAttribute("activePage", "productos");
        model.addAttribute("producto", new Producto());
        if (!esProveedor(session)) {
            model.addAttribute("proveedores", proveedorRepository.findAll());
        }
        model.addAttribute("button", "Crear Producto");
        return "CRUDs/ProductoForm";
    }

    @PostMapping("/CRUDs/ProductoForm")
    public String guardar(
            Producto producto,
            @RequestParam(value = "proveedorId", required = false) Long proveedorId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (esProveedor(session)) {
            Proveedor prov = getProveedorActual(session);
            if (prov == null) {
                return "redirect:/";
            }
            if (producto.getId() != null) {
                Producto existente = productoService.findById(producto.getId());
                if (existente != null && (existente.getProveedor() == null
                        || !prov.getId().equals(existente.getProveedor().getId()))) {
                    redirectAttributes.addFlashAttribute("error", "No puedes modificar productos de otro proveedor.");
                    return "redirect:/CRUDs/ProductoListar";
                }
            }
            producto.setProveedor(proveedorRepository.findById(prov.getId()).orElse(null));
        } else if (proveedorId != null && proveedorId > 0) {
            producto.setProveedor(proveedorRepository.findById(proveedorId).orElse(null));
        } else {
            producto.setProveedor(null);
        }

        productoService.save(producto);
        redirectAttributes.addFlashAttribute("success", "Producto guardado correctamente.");
        return "redirect:/CRUDs/ProductoListar";
    }

    @GetMapping("/CRUDs/ProductoForm/{id}")
    public String editar(@PathVariable("id") Long id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (id == null || id <= 0) {
            return "redirect:/CRUDs/ProductoListar";
        }
        Producto producto = productoService.findById(id);
        if (producto == null) {
            redirectAttributes.addFlashAttribute("error", "Producto no encontrado.");
            return "redirect:/CRUDs/ProductoListar";
        }

        if (esProveedor(session)) {
            Proveedor prov = getProveedorActual(session);
            if (prov == null || producto.getProveedor() == null || !prov.getId().equals(producto.getProveedor().getId())) {
                redirectAttributes.addFlashAttribute("error", "No tienes permiso para editar este producto.");
                return "redirect:/CRUDs/ProductoListar";
            }
        } else {
            model.addAttribute("proveedores", proveedorRepository.findAll());
        }

        model.addAttribute("titulo", "Editar Producto");
        model.addAttribute("activePage", "productos");
        model.addAttribute("producto", producto);
        model.addAttribute("button", "Guardar Cambios");
        return "CRUDs/ProductoForm";
    }

    @GetMapping("/CRUDs/eliminarProducto/{id}")
    public String eliminar(@PathVariable("id") Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (id != null && id > 0) {
            if (esProveedor(session)) {
                Proveedor prov = getProveedorActual(session);
                Producto existente = productoService.findById(id);
                if (existente == null || prov == null || existente.getProveedor() == null
                        || !prov.getId().equals(existente.getProveedor().getId())) {
                    redirectAttributes.addFlashAttribute("error", "No tienes permiso para eliminar este producto.");
                    return "redirect:/CRUDs/ProductoListar";
                }
            }
            try {
                productoService.delete(id);
                redirectAttributes.addFlashAttribute("success", "Producto eliminado.");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "No se puede eliminar este producto porque tiene ventas asociadas.");
            }
        }
        return "redirect:/CRUDs/ProductoListar";
    }
}
