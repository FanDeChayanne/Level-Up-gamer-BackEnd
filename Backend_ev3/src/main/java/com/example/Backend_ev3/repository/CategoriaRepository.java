package com.example.Backend_ev3.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Backend_ev3.entity.Categoria;

import java.util.Optional;

// JpaRepository<Entidad, TipoDelId> ya trae: findAll, findById, save, deleteById...
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
}
