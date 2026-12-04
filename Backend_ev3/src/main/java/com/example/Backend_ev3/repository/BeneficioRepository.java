package com.example.Backend_ev3.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Backend_ev3.entity.Beneficio;
import com.example.Backend_ev3.entity.Canje;

public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {
    List<Beneficio> findByActivoTrueOrderByCostoAsc();
}

