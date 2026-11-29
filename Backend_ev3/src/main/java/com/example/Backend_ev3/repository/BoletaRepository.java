package com.example.Backend_ev3.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Backend_ev3.entity.Boleta;
import java.util.List;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    // Para que un cliente vea solo SUS compras
    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
}
