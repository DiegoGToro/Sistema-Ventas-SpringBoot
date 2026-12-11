package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Dao.InterfaceCRUD;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.DetalleOrden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;

@Service
public class OrdenServiceImpl implements OrdenService {

    @Autowired
    private InterfaceCRUD<Orden> ordenDao;

    @Autowired
    private InterfaceCRUD<DetalleOrden> detalleOrdenDao;

    @Autowired
    private ProductoService productoService;

    @Override
    @Transactional(readOnly = true)
    public List<Orden> findAll() {
        return ordenDao.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Orden findById(Long id) {
        return ordenDao.findOne(id);
    }

    @Override
    @Transactional
    public void save(Orden orden) {
        ordenDao.save(orden);
    }

    @Override
    @Transactional
    public void registrarVenta(Orden orden, List<DetalleOrden> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("No se puede registrar una venta sin detalles.");
        }

        double totalCalculado = 0;
        for (DetalleOrden dt : detalles) {
            Producto producto = productoService.findById(dt.getProducto().getId());
            if (producto == null) {
                throw new IllegalArgumentException("Producto no encontrado.");
            }
            if (producto.getExistencias() < dt.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para el producto: " + producto.getNombre());
            }
            double subtotal = dt.getPrecio() * dt.getCantidad();
            dt.setTotal(subtotal);
            totalCalculado += subtotal;
        }

        orden.setTotal(totalCalculado);
        if (orden.getFechaCreacion() == null) {
            orden.setFechaCreacion(new Date());
        }
        if (orden.getNumero() == null || orden.getNumero().isEmpty()) {
            orden.setNumero(generarNumeroOrden());
        }

        ordenDao.save(orden);

        for (DetalleOrden dt : detalles) {
            dt.setOrden(orden);
            detalleOrdenDao.save(dt);
            productoService.descontarStock(dt.getProducto().getId(), (int) dt.getCantidad());
        }
    }

    @Override
    public String generarNumeroOrden() {
        List<Orden> ordenes = ordenDao.findAll();
        int numero = ordenes.size() + 1;
        return String.format("%08d", numero);
    }
}
