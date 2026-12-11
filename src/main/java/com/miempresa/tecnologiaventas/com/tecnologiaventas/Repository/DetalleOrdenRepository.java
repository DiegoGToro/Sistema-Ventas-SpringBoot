package com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.DetalleOrden;

@Repository
public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {
}
