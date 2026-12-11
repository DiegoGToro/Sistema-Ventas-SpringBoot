package com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Orden;

@Repository
public interface OrdenRepository extends JpaRepository<Orden, Long> {

    @Query("SELECT o FROM Orden o ORDER BY o.fechaCreacion DESC, o.Id DESC")
    Page<Orden> findRecientes(Pageable pageable);

    @Query("SELECT o FROM Orden o WHERE o.usuario.Id = :usuarioId ORDER BY o.fechaCreacion DESC, o.Id DESC")
    Page<Orden> findRecientesPorUsuario(@Param("usuarioId") Long usuarioId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(o.Total), 0) FROM Orden o")
    double sumarTotalGlobal();

    @Query("SELECT COALESCE(SUM(o.Total), 0) FROM Orden o WHERE o.usuario.Id = :usuarioId")
    double sumarTotalPorUsuario(@Param("usuarioId") Long usuarioId);

    @Query("SELECT COUNT(o) FROM Orden o WHERE o.usuario.Id = :usuarioId")
    long countByUsuarioId(@Param("usuarioId") Long usuarioId);
}
