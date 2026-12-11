package com.miempresa.tecnologiaventas.com.tecnologiaventas.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Proveedor;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Usuario;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.ProveedorRepository;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.UsuarioRepository;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Service.OrdenService;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Service.ProductoService;

import jakarta.servlet.http.HttpSession;

@Controller
public class InicioController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private OrdenService ordenService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @GetMapping("/General/Inicio")
    public String inicio(
            @RequestParam(value = "denied", required = false) String denied,
            Model model,
            HttpSession session) {
        if (denied != null) {
            model.addAttribute("error", "No tienes permisos para acceder a esa sección con tu rol actual.");
        }

        String rol = String.valueOf(session.getAttribute("usuarioRol"));
        long totalProductos;
        long productosBajoStock;
        long totalVentas = 0;
        double ingresosTotales = 0;
        List<Orden> ultimasVentas = List.of();

        // Todas las métricas se calculan con COUNT/SUM y LIMIT 5 directo en SQL (cero findAll en RAM)
        if ("PROVEEDOR".equals(rol) && session.getAttribute("proveedorActual") instanceof Proveedor prov) {
            totalProductos = productoService.countByProveedor(prov.getId());
            productosBajoStock = productoService.countBajoStockPorProveedor(prov.getId(), 5);
        } else if ("USUARIO".equals(rol) && session.getAttribute("usuarioActual") instanceof Usuario usr) {
            totalProductos = productoService.countAll();
            productosBajoStock = productoService.countBajoStock(5);
            totalVentas = ordenService.countByUsuario(usr.getId());
            ingresosTotales = ordenService.sumarTotalPorUsuario(usr.getId());
            ultimasVentas = ordenService.findPagePorUsuario(usr.getId(), PageRequest.of(0, 5)).getContent();
        } else {
            totalProductos = productoService.countAll();
            productosBajoStock = productoService.countBajoStock(5);
            totalVentas = ordenService.countAll();
            ingresosTotales = ordenService.sumarTotalGlobal();
            ultimasVentas = ordenService.findPageRecientes(PageRequest.of(0, 5)).getContent();
            model.addAttribute("totalUsuarios", usuarioRepository.countByRolUsuario((byte) 1));
            model.addAttribute("totalAdmins", usuarioRepository.countByRolUsuario((byte) 2));
            model.addAttribute("totalProveedores", proveedorRepository.count());
        }

        model.addAttribute("titulo", "Panel Principal");
        model.addAttribute("activePage", "inicio");
        model.addAttribute("totalProductos", totalProductos);
        model.addAttribute("productosBajoStock", productosBajoStock);
        model.addAttribute("totalVentas", totalVentas);
        model.addAttribute("ingresosTotales", ingresosTotales);
        model.addAttribute("ultimasVentas", ultimasVentas);

        return "General/Inicio";
    }
}
