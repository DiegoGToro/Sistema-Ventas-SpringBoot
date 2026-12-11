package com.miempresa.tecnologiaventas.com.tecnologiaventas.Controller;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.DetalleOrden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Usuario;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Service.OrdenService;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Service.ProductoService;

import jakarta.servlet.http.HttpSession;

@Controller
public class VentaController {

    private final Logger LOGGER = LoggerFactory.getLogger(VentaController.class);

    @Autowired
    private ProductoService productoService;

    @Autowired
    private OrdenService ordenService;

    @GetMapping("/VentaForm")
    public String redirigirVentaForm() {
        return "redirect:/CRUDs/VentaForm";
    }

    @GetMapping("/CRUDs/VentaForm")
    @SuppressWarnings("unchecked")
    public String mostrarFormularioVenta(Model model, HttpSession session) {
        Orden orden = (Orden) session.getAttribute("orden");
        if (orden == null) {
            orden = new Orden();
            session.setAttribute("orden", orden);
        }

        List<DetalleOrden> detalles = (List<DetalleOrden>) session.getAttribute("detalles");
        if (detalles == null) {
            detalles = new ArrayList<>();
            session.setAttribute("detalles", detalles);
        }

        double subtotal = detalles.stream().mapToDouble(DetalleOrden::getTotal).sum();
        orden.setTotal(subtotal);

        List<Producto> productos = productoService.findDisponibles();

        model.addAttribute("titulo", "Nueva Venta");
        model.addAttribute("activePage", "ventas");
        model.addAttribute("productos", productos);
        model.addAttribute("orden", orden);
        model.addAttribute("detalles", detalles);
        model.addAttribute("totalCarrito", subtotal);

        return "CRUDs/VentaForm";
    }

    @PostMapping("/CRUDs/agregarProducto")
    @SuppressWarnings("unchecked")
    public String agregarProducto(
            @RequestParam Long productoId,
            @RequestParam int cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (cantidad <= 0) {
            redirectAttributes.addFlashAttribute("error", "La cantidad debe ser mayor a cero.");
            return "redirect:/CRUDs/VentaForm";
        }

        Producto producto = productoService.findById(productoId);
        if (producto == null) {
            redirectAttributes.addFlashAttribute("error", "El producto seleccionado no existe.");
            return "redirect:/CRUDs/VentaForm";
        }

        List<DetalleOrden> detalles = (List<DetalleOrden>) session.getAttribute("detalles");
        if (detalles == null) {
            detalles = new ArrayList<>();
            session.setAttribute("detalles", detalles);
        }

        // Verificar si ya existe en el carrito para acumular cantidad y validar stock real
        DetalleOrden existente = null;
        for (DetalleOrden dt : detalles) {
            if (dt.getProducto() != null && dt.getProducto().getId().equals(producto.getId())) {
                existente = dt;
                break;
            }
        }

        double cantidadFinal = cantidad + (existente != null ? existente.getCantidad() : 0);
        if (cantidadFinal > producto.getExistencias()) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Stock insuficiente para '" + producto.getNombre() + "'. Disponible: " + producto.getExistencias() + ".");
            return "redirect:/CRUDs/VentaForm";
        }

        if (existente != null) {
            existente.setCantidad(cantidadFinal);
            existente.setTotal(cantidadFinal * producto.getPrecio());
        } else {
            DetalleOrden detalleOrden = new DetalleOrden();
            detalleOrden.setProducto(producto);
            detalleOrden.setNombre(producto.getNombre());
            detalleOrden.setCantidad(cantidad);
            detalleOrden.setPrecio(producto.getPrecio());
            detalleOrden.setTotal(cantidad * producto.getPrecio());
            detalles.add(detalleOrden);
        }

        session.setAttribute("detalles", detalles);
        redirectAttributes.addFlashAttribute("success", "Producto agregado al carrito.");
        return "redirect:/CRUDs/VentaForm";
    }

    @PostMapping("/CRUDs/eliminarDetalle/{index}")
    @SuppressWarnings("unchecked")
    public String eliminarDetalle(@PathVariable int index, HttpSession session, RedirectAttributes redirectAttributes) {
        List<DetalleOrden> detalles = (List<DetalleOrden>) session.getAttribute("detalles");
        if (detalles != null && index >= 0 && index < detalles.size()) {
            detalles.remove(index);
            session.setAttribute("detalles", detalles);
            redirectAttributes.addFlashAttribute("success", "Producto retirado del carrito.");
        }
        return "redirect:/CRUDs/VentaForm";
    }

    @PostMapping("/CRUDs/vaciarCarrito")
    public String vaciarCarrito(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute("orden");
        session.removeAttribute("detalles");
        redirectAttributes.addFlashAttribute("success", "Carrito vaciado.");
        return "redirect:/CRUDs/VentaForm";
    }

    @PostMapping("/CRUDs/guardarVenta")
    @SuppressWarnings("unchecked")
    public String guardarVenta(HttpSession session, RedirectAttributes redirectAttributes) {
        LOGGER.info("Guardando venta...");

        Orden orden = (Orden) session.getAttribute("orden");
        List<DetalleOrden> detalles = (List<DetalleOrden>) session.getAttribute("detalles");

        if (orden == null || detalles == null || detalles.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Agrega al menos un producto al carrito antes de registrar la venta.");
            return "redirect:/CRUDs/VentaForm";
        }

        Object usuarioObj = session.getAttribute("usuarioActual");
        if (usuarioObj instanceof Usuario u) {
            orden.setUsuario(u);
        }

        try {
            ordenService.registrarVenta(orden, detalles);
            session.removeAttribute("orden");
            session.removeAttribute("detalles");
            redirectAttributes.addFlashAttribute("success", "Venta #" + orden.getNumero() + " registrada exitosamente.");
            return "redirect:/CRUDs/VentaListar";
        } catch (Exception e) {
            LOGGER.error("Error al registrar venta", e);
            redirectAttributes.addFlashAttribute("error", "Error al registrar la venta: " + e.getMessage());
            return "redirect:/CRUDs/VentaForm";
        }
    }

    @GetMapping("/CRUDs/VentaListar")
    public String listarVentas(
            @RequestParam(defaultValue = "0") int page,
            Model model,
            HttpSession session) {
        int safePage = Math.max(0, page);
        String rol = String.valueOf(session.getAttribute("usuarioRol"));
        Page<Orden> pagina;
        double totalVendido;

        if ("USUARIO".equals(rol) && session.getAttribute("usuarioActual") instanceof Usuario usr) {
            pagina = ordenService.findPagePorUsuario(usr.getId(), PageRequest.of(safePage, 12));
            totalVendido = ordenService.sumarTotalPorUsuario(usr.getId());
            model.addAttribute("titulo", "Mis Ventas");
        } else {
            pagina = ordenService.findPageRecientes(PageRequest.of(safePage, 12));
            totalVendido = ordenService.sumarTotalGlobal();
            model.addAttribute("titulo", "Historial de Ventas");
        }

        model.addAttribute("activePage", "historial");
        model.addAttribute("ordenes", pagina.getContent());
        model.addAttribute("page", pagina);
        model.addAttribute("totalVendido", totalVendido);
        return "CRUDs/VentaListar";
    }
}
