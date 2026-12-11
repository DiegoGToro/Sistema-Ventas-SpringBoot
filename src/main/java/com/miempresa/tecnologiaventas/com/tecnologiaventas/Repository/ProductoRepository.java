package com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p ORDER BY p.Id DESC")
    Page<Producto> findAllOrdenado(Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.proveedor.Id = :proveedorId ORDER BY p.Id DESC")
    Page<Producto> findByProveedorId(@Param("proveedorId") Long proveedorId, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.Existencias > 0 ORDER BY p.Nombre ASC")
    List<Producto> findDisponibles();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.Existencias <= :umbral")
    long countBajoStock(@Param("umbral") int umbral);

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.proveedor.Id = :proveedorId")
    long countByProveedorId(@Param("proveedorId") Long proveedorId);

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.proveedor.Id = :proveedorId AND p.Existencias <= :umbral")
    long countBajoStockPorProveedor(@Param("proveedorId") Long proveedorId, @Param("umbral") int umbral);

    /**
     * Descuento de stock atómico en base de datos para evitar sobreventa bajo alta concurrencia.
     * Retorna 1 si se descontó correctamente, 0 si el producto no existe o no tiene stock suficiente.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Producto p SET p.Existencias = p.Existencias - :cantidad WHERE p.Id = :id AND p.Existencias >= :cantidad")
    int descontarStockAtomico(@Param("id") Long id, @Param("cantidad") int cantidad);
}
