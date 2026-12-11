package com.miempresa.tecnologiaventas.com.tecnologiaventas.Controller;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttributes;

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
}
