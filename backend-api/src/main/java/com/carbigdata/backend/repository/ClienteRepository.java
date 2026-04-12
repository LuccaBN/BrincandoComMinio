package com.carbigdata.backend.repository;

import com.carbigdata.backend.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByNroCpf(String nroCpf);
    boolean existsByNroCpf(String nroCpf);
    boolean existsByNroCpfAndCodClienteNot(String nroCpf, Long codCliente);
}