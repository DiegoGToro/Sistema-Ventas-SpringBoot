package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.List;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;

public interface ProductoService {
    List<Producto> findAll();
    Producto findById(Long id);
    void save(Producto producto);
    void delete(Long id);
    void descontarStock(Long productoId, int cantidad);
}
