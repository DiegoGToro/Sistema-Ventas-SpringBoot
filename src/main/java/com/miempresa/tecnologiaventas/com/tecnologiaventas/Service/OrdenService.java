package com.miempresa.tecnologiaventas.com.tecnologiaventas.Service;

import java.util.List;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.DetalleOrden;
import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;

public interface OrdenService {

    List<Orden> findAll();

    Orden findById(Long id);

    void save(Orden orden);

    void registrarVenta(Orden orden, List<DetalleOrden> detalles);

    String generarNumeroOrden();
}
