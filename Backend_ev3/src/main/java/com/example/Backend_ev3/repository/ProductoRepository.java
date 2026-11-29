package com.example.Backend_ev3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Backend_ev3.entity.Producto;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // SELECT * FROM producto WHERE categoria_id = ?
    List<Producto> findByCategoriaId(Long categoriaId);

    // SELECT COUNT(*) > 0 FROM producto WHERE categoria_id = ?
    boolean existsByCategoriaId(Long categoriaId);
}
