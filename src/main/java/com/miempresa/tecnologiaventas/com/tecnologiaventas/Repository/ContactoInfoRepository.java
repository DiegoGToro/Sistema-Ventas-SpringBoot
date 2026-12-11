package com.miempresa.tecnologiaventas.com.tecnologiaventas.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.miempresa.tecnologiaventas.com.tecnologiaventas.MOdels.Entity.ContactoInfo;

@Repository
public interface ContactoInfoRepository extends JpaRepository<ContactoInfo, Long> {

    @Query(
            value = "SELECT c FROM ContactoInfo c LEFT JOIN FETCH c.proveedor ORDER BY c.Id DESC",
            countQuery = "SELECT COUNT(c) FROM ContactoInfo c")
    Page<ContactoInfo> findAllConProveedor(Pageable pageable);
}
