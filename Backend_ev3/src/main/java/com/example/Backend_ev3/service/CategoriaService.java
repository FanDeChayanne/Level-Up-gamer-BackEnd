package com.example.Backend_ev3.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Backend_ev3.dto.CategoriaRequest;
import com.example.Backend_ev3.dto.CategoriaResponse;
import com.example.Backend_ev3.entity.Categoria;
import com.example.Backend_ev3.exception.RecursoNoEncontradoException;
import com.example.Backend_ev3.exception.ReglaNegocioException;
import com.example.Backend_ev3.repository.CategoriaRepository;
import com.example.Backend_ev3.repository.ProductoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor // Lombok genera el constructor con los campos final (inyección de dependencias)
@Transactional(readOnly = true) // Por defecto, los metodos solo leen
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CategoriaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional // Sobrescribe readOnly: este método escribe
    public CategoriaResponse crear(CategoriaRequest request) {
        if (categoriaRepository.existsByNombre(request.nombre())) {
            throw new ReglaNegocioException("Ya existe una categoría con ese nombre");
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(request.nombre());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        categoria.setNombre(request.nombre()); // JPA detecta el cambio y hace el UPDATE solo
        return toResponse(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        // Regla de negocio: no se borra una categoría que todavía tiene productos
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }

    private CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre());
    }
}