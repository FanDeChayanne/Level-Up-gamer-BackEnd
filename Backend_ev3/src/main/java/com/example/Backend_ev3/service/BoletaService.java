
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
import com.example.Backend_ev3.entity.MetodoEnvio;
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
    private static final Set<String> ESTADOS = Set.of(
            "pendiente", "en_camino", "entregada", "cancelada"
    );

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public static final int PESOS_POR_PUNTO = 80;
    public static final int DESCUENTO_DUOC_PORCENTAJE = 20;

    /**
     * Crea una boleta (compra). Reglas de negocio:
     * 1. Cada producto debe existir.
     * 2. Debe haber stock suficiente.
     * 3. Se descuenta el stock.
     * 4. El precio y el total los calcula el servidor.
     * Si cualquier paso falla, @Transactional revierte TODO.
     */
    @Transactional
    public BoletaResponse crear(String correoUsuario, BoletaRequest request) {
        Usuario usuario = usuarioRepository.buscarParaActualizar(correoUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // 400 si el método de envío no existe
        MetodoEnvio metodo = MetodoEnvio.desdeCodigo(request.metodoEnvio());

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setEstado("pendiente");

        int subtotal = 0;

        for (ItemRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(
                            () -> new RecursoNoEncontradoException(
                                    "Producto no encontrado: " + item.productoId()
                            )
                    );

            if (producto.getStock() < item.cantidad()) {
                throw new ReglaNegocioException(
                        "Stock insuficiente para '" + producto.getNombre()
                                + "'. Disponible: " + producto.getStock()
                );
            }

            // Descontar stock
            producto.setStock(producto.getStock() - item.cantidad());

            int subtotalItem = producto.getPrecio() * item.cantidad();

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotalItem);

            boleta.agregarDetalle(detalle);

            subtotal += subtotalItem;
        }

        // Descuento y envío los decide el servidor, no el cliente
        int descuento = esCorreoDuoc(usuario.getCorreo())
                ? (int) Math.round(subtotal * DESCUENTO_DUOC_PORCENTAJE / 100.0)
                : 0;

        int envio = metodo.getPrecio();

        boleta.setSubtotal(subtotal);
        boleta.setDescuento(descuento);
        boleta.setEnvio(envio);
        boleta.setMetodoEnvio(metodo.getCodigo());
        boleta.setTotal(subtotal - descuento + envio);

        int ganados = puntosGanados(boleta);

        usuario.setPuntos(usuario.getPuntos() + ganados);
        usuario.setPuntosAcumulados(usuario.getPuntosAcumulados() + ganados);

        return toResponse(boletaRepository.save(boleta));
    }

    // Beneficio estudiantil: se deduce del correo del usuario autenticado
    private static boolean esCorreoDuoc(String correo) {
        String c = correo.toLowerCase();
        return c.endsWith("@duoc.cl")
                || c.endsWith("@profesor.duoc.cl");
    }

    // 1 punto por cada $80 pagados en productos (con descuento, sin envío).
    // Boletas antiguas sin desglose (subtotal = 0) usan el total.
    static int puntosGanados(Boleta b) {
        int base = b.getSubtotal() > 0
                ? b.getSubtotal() - b.getDescuento()
                : b.getTotal();

        return base / PESOS_POR_PUNTO;
    }

    // Para ADMIN y VENDEDOR: todas las órdenes
    public List<BoletaResponse> listarTodas() {
        return boletaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Para el CLIENTE: solo sus compras
    public List<BoletaResponse> listarDeUsuario(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        return boletaRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Un cliente solo puede ver SUS boletas; admin/vendedor ven cualquiera
    public BoletaResponse obtener(Long id, String correo, boolean esPersonal) {
        Boleta boleta = buscar(id);

        if (!esPersonal && !boleta.getUsuario().getCorreo().equals(correo)) {
            throw new AccessDeniedException("La boleta pertenece a otro usuario");
        }

        return toResponse(boleta);
    }

    // Solo ADMIN. Si se cancela, se devuelve el stock.
    @Transactional
    public BoletaResponse cambiarEstado(Long id, String nuevoEstado) {
        if (!ESTADOS.contains(nuevoEstado)) {
            throw new ReglaNegocioException(
                    "Estado inválido. Permitidos: " + ESTADOS
            );
        }

        Boleta boleta = buscar(id);

        if (boleta.getEstado().equals("cancelada")) {
            throw new ReglaNegocioException("La boleta ya está cancelada");
        }

        if (nuevoEstado.equals("cancelada")) {
            for (DetalleBoleta d : boleta.getDetalles()) {
                Producto p = d.getProducto();
                p.setStock(p.getStock() + d.getCantidad());
            }

            Usuario u = usuarioRepository
                    .buscarParaActualizar(boleta.getUsuario().getCorreo())
                    .orElseThrow();

            int ganados = puntosGanados(boleta);

            u.setPuntos(Math.max(0, u.getPuntos() - ganados));
            u.setPuntosAcumulados(
                    Math.max(0, u.getPuntosAcumulados() - ganados)
            );
        }

        boleta.setEstado(nuevoEstado);

        return toResponse(boleta);
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(
                        () -> new RecursoNoEncontradoException(
                                "Boleta no encontrada: " + id
                        )
                );
    }

    private BoletaResponse toResponse(Boleta b) {
        List<DetalleResponse> detalles = b.getDetalles()
                .stream()
                .map(d -> new DetalleResponse(
                        d.getProducto().getId(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()
                ))
                .toList();

        return new BoletaResponse(
                b.getId(),
                b.getFecha(),
                b.getEstado(),
                b.getTotal(),
                b.getUsuario().getId(),
                b.getUsuario().getNombre(),
                detalles,
                puntosGanados(b),
                b.getSubtotal(),
                b.getDescuento(),
                b.getEnvio(),
                b.getMetodoEnvio()
        );
    }
}
