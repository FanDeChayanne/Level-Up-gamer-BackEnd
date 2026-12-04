package com.example.Backend_ev3.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Backend_ev3.entity.Canje;

public interface CanjeRepository extends JpaRepository<Canje, Long> {
    List<Canje> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
}