package com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("SELECT u FROM Usuario u WHERE LOWER(u.Email) = LOWER(:email)")
    Optional<Usuario> findByEmailIgnoreCase(@Param("email") String email);

    @Query("SELECT u FROM Usuario u WHERE u.RolUsuario = :rol ORDER BY u.Id DESC")
    Page<Usuario> findByRolUsuario(@Param("rol") byte rol, Pageable pageable);

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.RolUsuario = :rol")
    long countByRolUsuario(@Param("rol") byte rol);
}
