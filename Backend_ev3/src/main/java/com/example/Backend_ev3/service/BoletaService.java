package com.example.Backend_ev3.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Backend_ev3.dto.BoletaRequest;
import com.example.Backend_ev3.dto.BoletaResponse;
import com.example.Backend_ev3.dto.DetalleResponse;
import com.example.Backend_ev3.dto.ItemRequest;
import com.example.Backend_ev3.entity.Boleta;
import com.example.Backend_ev3.entity.DetalleBoleta;
import com.example.Backend_ev3.entity.Producto;
import com.example.Backend_ev3.entity.Usuario;
import com.example.Backend_ev3.exception.RecursoNoEncontradoException;
import com.example.Backend_ev3.exception.ReglaNegocioException;
import com.example.Backend_ev3.repository.BoletaRepository;
import com.example.Backend_ev3.repository.ProductoRepository;
import com.example.Backend_ev3.repository.UsuarioRepository;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoletaService {

    // Estados validos de una boleta
    private static final Set<String> ESTADOS = Set.of("pendiente", "en_camino", "entregada", "cancelada");

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    public static final int PESOS_POR_PUNTO = 80;

    /**
     * Crea una boleta (compra). Reglas de negocio:
     * 1. Cada producto debe existir.
     * 2. Debe haber stock suficiente.
     * 3. Se descuenta el stock.
     * 4. El precio y el total los calcula el servidor (no se confía en el cliente).
     * Si cualquier paso falla, @Transactional revierte TODO (no queda stock
     * descontado a medias).
     */
    @Transactional
    public BoletaResponse crear(String correoUsuario, BoletaRequest request) {
        Usuario usuario = usuarioRepository.buscarParaActualizar(correoUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setEstado("pendiente");

        int total = 0;
        for (ItemRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(
                            () -> new RecursoNoEncontradoException("Producto no encontrado: " + item.productoId()));

            if (producto.getStock() < item.cantidad()) {
                throw new ReglaNegocioException("Stock insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + producto.getStock());
            }

            // Descontar stock (JPA hace el UPDATE al terminar la transacción)
            producto.setStock(producto.getStock() - item.cantidad());

            int subtotal = producto.getPrecio() * item.cantidad();

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio()); // precio congelado al momento de la compra
            detalle.setSubtotal(subtotal);
            boleta.agregarDetalle(detalle);

            total += subtotal;
        }
        boleta.setTotal(total);

        int ganados = total / PESOS_POR_PUNTO;
        usuario.setPuntos(usuario.getPuntos() + ganados);
        usuario.setPuntosAcumulados(usuario.getPuntosAcumulados() + ganados);

        return toResponse(boletaRepository.save(boleta));
    }

    // Para ADMIN y VENDEDOR: todas las órdenes
    public List<BoletaResponse> listarTodas() {
        return boletaRepository.findAll().stream().map(this::toResponse).toList();
    }

    // Para el CLIENTE: solo sus compras
    public List<BoletaResponse> listarDeUsuario(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return boletaRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId())
                .stream().map(this::toResponse).toList();
    }

    // Un cliente solo puede ver SUS boletas; admin/vendedor ven cualquiera
    public BoletaResponse obtener(Long id, String correo, boolean esPersonal) {
        Boleta boleta = buscar(id);
        if (!esPersonal && !boleta.getUsuario().getCorreo().equals(correo)) {
            throw new AccessDeniedException("La boleta pertenece a otro usuario");
        }
        return toResponse(boleta);
    }

    // Solo ADMIN (se controlará en el controlador). Si se cancela, se devuelve el
    // stock.
    @Transactional
    public BoletaResponse cambiarEstado(Long id, String nuevoEstado) {
        if (!ESTADOS.contains(nuevoEstado)) {
            throw new ReglaNegocioException("Estado inválido. Permitidos: " + ESTADOS);
        }
        Boleta boleta = buscar(id);
        if (boleta.getEstado().equals("cancelada")) {
            throw new ReglaNegocioException("La boleta ya está cancelada");
        }
        if (nuevoEstado.equals("cancelada")) {
            for (DetalleBoleta d : boleta.getDetalles()) {
                Producto p = d.getProducto();
                p.setStock(p.getStock() + d.getCantidad()); // devuelve las unidades al inventario
            }

            Usuario u = usuarioRepository.buscarParaActualizar(boleta.getUsuario().getCorreo()).orElseThrow();
            int ganados = boleta.getTotal() / PESOS_POR_PUNTO;
            u.setPuntos(Math.max(0, u.getPuntos() - ganados));
            u.setPuntosAcumulados(Math.max(0, u.getPuntosAcumulados() - ganados));
        }
        boleta.setEstado(nuevoEstado);
        return toResponse(boleta);
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada: " + id));
    }

    private BoletaResponse toResponse(Boleta b) {
        List<DetalleResponse> detalles = b.getDetalles().stream()
                .map(d -> new DetalleResponse(d.getProducto().getId(), d.getProducto().getNombre(),
                        d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()))
                .toList();
                
         return new BoletaResponse(
            b.getId(),
            b.getFecha(),
            b.getEstado(),
            b.getTotal(),
            b.getUsuario().getId(),
            b.getUsuario().getNombre(),
            detalles,
            b.getTotal() / PESOS_POR_PUNTO
    );
    }
}