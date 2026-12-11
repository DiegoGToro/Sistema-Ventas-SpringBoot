package com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Proveedor;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    @Query("SELECT p FROM Proveedor p WHERE LOWER(p.Email) = LOWER(:email)")
    Optional<Proveedor> findByEmailIgnoreCase(@Param("email") String email);
}
