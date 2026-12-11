package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;

public interface ProductoService {
    List<Producto> findAll();
    List<Producto> findDisponibles();
    Page<Producto> findPage(Pageable pageable);
    Page<Producto> findPageByProveedor(Long proveedorId, Pageable pageable);
    Producto findById(Long id);
    void save(Producto producto);
    void delete(Long id);
    void descontarStock(Long productoId, int cantidad);
    long countAll();
    long countBajoStock(int umbral);
    long countByProveedor(Long proveedorId);
    long countBajoStockPorProveedor(Long proveedorId, int umbral);
}
