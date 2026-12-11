package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.DetalleOrden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.DetalleOrdenRepository;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository.OrdenRepository;

@Service
public class OrdenServiceImpl implements OrdenService {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private DetalleOrdenRepository detalleOrdenRepository;

    @Autowired
    private ProductoService productoService;

    @Override
    @Transactional(readOnly = true)
    public List<Orden> findAll() {
        return ordenRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Orden> findPageRecientes(Pageable pageable) {
        return ordenRepository.findRecientes(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Orden> findPagePorUsuario(Long usuarioId, Pageable pageable) {
        return ordenRepository.findRecientesPorUsuario(usuarioId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Orden findById(Long id) {
        return ordenRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void save(Orden orden) {
        ordenRepository.save(orden);
    }

    @Override
    @Transactional
    public void registrarVenta(Orden orden, List<DetalleOrden> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("No se puede registrar una venta sin detalles.");
        }

        // 1) Validar y descontar stock ATÓMICAMENTE en base de datos (evita sobreventa concurrente)
        double totalCalculado = 0;
        for (DetalleOrden dt : detalles) {
            if (dt.getProducto() == null || dt.getProducto().getId() == null) {
                throw new IllegalArgumentException("Detalle sin producto válido.");
            }
            Long prodId = dt.getProducto().getId();
            int qty = (int) dt.getCantidad();
            Producto producto = productoService.findById(prodId);
            if (producto == null) {
                throw new IllegalArgumentException("Producto no encontrado (ID: " + prodId + ").");
            }
            // UPDATE atómico: si otro usuario agotó el stock milisegundos antes, lanza excepción y hace rollback
            productoService.descontarStock(prodId, qty);

            double precioActual = producto.getPrecio();
            double subtotal = precioActual * qty;
            dt.setProducto(producto);
            dt.setNombre(producto.getNombre());
            dt.setPrecio(precioActual);
            dt.setTotal(subtotal);
            totalCalculado += subtotal;
        }

        // 2) Persistir orden para obtener ID único autoincremental y generar número sin colisiones
        orden.setTotal(totalCalculado);
        if (orden.getFechaCreacion() == null) {
            orden.setFechaCreacion(new Date());
        }
        orden.setNumero("PENDIENTE");
        Orden ordenGuardada = ordenRepository.saveAndFlush(orden);

        String numeroUnico = String.format("ORD-%08d", ordenGuardada.getId());
        ordenGuardada.setNumero(numeroUnico);
        orden.setNumero(numeroUnico);
        ordenRepository.save(ordenGuardada);

        // 3) Guardar detalles enlazados a la orden
        for (DetalleOrden dt : detalles) {
            dt.setOrden(ordenGuardada);
            detalleOrdenRepository.save(dt);
        }
    }

    @Override
    public String generarNumeroOrden() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return ordenRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByUsuario(Long usuarioId) {
        return ordenRepository.countByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public double sumarTotalGlobal() {
        return ordenRepository.sumarTotalGlobal();
    }

    @Override
    @Transactional(readOnly = true)
    public double sumarTotalPorUsuario(Long usuarioId) {
        return ordenRepository.sumarTotalPorUsuario(usuarioId);
    }
}
