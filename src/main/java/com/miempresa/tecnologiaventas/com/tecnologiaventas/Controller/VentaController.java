package com.miempresa.tecnologiaventas.com.tecnologiaventas.Controller;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.DetalleOrden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Service.OrdenService;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Service.ProductoService;

import jakarta.servlet.http.HttpSession;

@Controller
@SessionAttributes("venta")
public class VentaController {

    private final Logger LOGGER = LoggerFactory.getLogger(VentaController.class);

    @Autowired
    private ProductoService productoService;

    @Autowired
    private OrdenService ordenService;

    @GetMapping("/VentaForm")
    public String inicio(Model model) {
        LOGGER.info("Ingresamos a las Ventas para el Usuario");
        return "VentaForm";
    }

    @GetMapping("/CRUDs/VentaForm")
    @SuppressWarnings("unchecked")
    public String listar(Model model, HttpSession session) {
        Orden orden = (Orden) session.getAttribute("orden");
        if (orden == null) {
            orden = new Orden();
            session.setAttribute("orden", orden);
        }

        List<DetalleOrden> detalles = (List<DetalleOrden>) session.getAttribute("detalles");
        if (detalles == null) {
            detalles = new ArrayList<DetalleOrden>();
            session.setAttribute("detalles", detalles);
        }

        List<Producto> productos = productoService.findAll();

        model.addAttribute("productos", productos);
        model.addAttribute("orden", orden);
        model.addAttribute("detalles", detalles);

        return "CRUDs/VentaForm";
    }

    @PostMapping("/CRUDs/agregarProducto")
    public String agregarProducto(@RequestParam Long productoId, @RequestParam double cantidad, HttpSession session, RedirectAttributes redirectAttributes) {
        LOGGER.info("Agregando producto al carrito");

        // Validación de cantidad
        if (cantidad <= 0) {
            redirectAttributes.addFlashAttribute("error", "La cantidad debe ser mayor a cero");
            return "redirect:/CRUDs/VentaForm";
        }

        // Consulta el producto
        Producto producto = productoService.findById(productoId);
        if (producto == null) {
            redirectAttributes.addFlashAttribute("error", "El producto no existe");
            return "redirect:/CRUDs/VentaForm";
        }

        // Recupera la lista de detalles de la sesión
        List<DetalleOrden> detalles = (List<DetalleOrden>) session.getAttribute("detalles");
        if (detalles == null) {
            detalles = new ArrayList<DetalleOrden>();
            session.setAttribute("detalles", detalles);
        }

        // Crea un nuevo DetalleOrden
        DetalleOrden detalleOrden = new DetalleOrden();
        detalleOrden.setNombre(producto.getNombre());
        detalleOrden.setCantidad(cantidad);
        detalleOrden.setPrecio(producto.getPrecio());
        detalleOrden.setTotal(cantidad * producto.getPrecio());

        // Añade el DetalleOrden a la lista y actualiza la sesión
        detalles.add(detalleOrden);
        session.setAttribute("detalles", detalles);

        // Redirige a la página de VentaForm
        return "redirect:/CRUDs/VentaForm";
    }

    @PostMapping("/CRUDs/guardarVenta")
    public String guardarVenta(HttpSession session, RedirectAttributes redirectAttributes) {
        LOGGER.info("Guardando la venta");

        // Recupera "orden" (Orden) y "detalles" (List<DetalleOrden>) desde HttpSession
        Orden orden = (Orden) session.getAttribute("orden");
        List<DetalleOrden> detalles = (List<DetalleOrden>) session.getAttribute("detalles");

        // Validaciones
        if (orden == null || detalles == null || detalles.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No se puede guardar la venta. Detalles incompletos.");
            return "redirect:/CRUDs/VentaForm";
        }

        // Calcula el total de la orden
        double total = 0.0;
        for (DetalleOrden detalle : detalles) {
            total += detalle.getTotal();
        }
        orden.setTotal(total);

        // Invoca ordenService.registrarVenta(orden, detalles)
        try {
            ordenService.registrarVenta(orden, detalles);
            redirectAttributes.addFlashAttribute("success", "Venta registrada exitosamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar la venta: " + e.getMessage());
            return "redirect:/CRUDs/VentaForm";
        }

        // Elimina los atributos "orden" y "detalles" de HttpSession
        session.removeAttribute("orden");
        session.removeAttribute("detalles");

        // Redirige a la página de VentaListar
        return "redirect:/CRUDs/VentaListar";
    }
}
