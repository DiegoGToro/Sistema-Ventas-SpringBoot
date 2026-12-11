package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.DetalleOrden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;

public interface OrdenService {
    List<Orden> findAll();
    Page<Orden> findPageRecientes(Pageable pageable);
    Page<Orden> findPagePorUsuario(Long usuarioId, Pageable pageable);
    Orden findById(Long id);
    void save(Orden orden);
    void registrarVenta(Orden orden, List<DetalleOrden> detalles);
    String generarNumeroOrden();
    long countAll();
    long countByUsuario(Long usuarioId);
    double sumarTotalGlobal();
    double sumarTotalPorUsuario(Long usuarioId);
}
