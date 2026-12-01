package com.example.Backend_ev3.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Backend_ev3.dto.BeneficioResponse;
import com.example.Backend_ev3.dto.CanjeResponse;
import com.example.Backend_ev3.entity.Beneficio;
import com.example.Backend_ev3.entity.Canje;
import com.example.Backend_ev3.entity.Usuario;
import com.example.Backend_ev3.exception.RecursoNoEncontradoException;
import com.example.Backend_ev3.exception.ReglaNegocioException;
import com.example.Backend_ev3.repository.BeneficioRepository;
import com.example.Backend_ev3.repository.CanjeRepository;
import com.example.Backend_ev3.repository.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BeneficioService {

    private final BeneficioRepository beneficioRepository;
    private final CanjeRepository canjeRepository;
    private final UsuarioRepository usuarioRepository;

    public List<BeneficioResponse> listar() {
        return beneficioRepository.findByActivoTrueOrderByCostoAsc().stream()
                .map(b -> new BeneficioResponse(b.getId(), b.getNombre(), b.getCosto())).toList();
    }

    /**
     * Reglas: el beneficio debe existir y estar activo; el costo lo define el
     * servidor;
     * el saldo debe alcanzar. Todo en una transacción con la fila del usuario
     * bloqueada.
     */
    @Transactional
    public CanjeResponse canjear(String correo, Long beneficioId) {
        Beneficio beneficio = beneficioRepository.findById(beneficioId)
                .filter(Beneficio::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Beneficio no disponible: " + beneficioId));

        Usuario usuario = usuarioRepository.buscarParaActualizar(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (usuario.getPuntos() < beneficio.getCosto()) {
            throw new ReglaNegocioException("Puntos insuficientes. Necesitas " + beneficio.getCosto()
                    + " y tienes " + usuario.getPuntos());
        }

        usuario.setPuntos(usuario.getPuntos() - beneficio.getCosto()); // acumulados NO se toca

        Canje canje = new Canje();
        canje.setUsuario(usuario);
        canje.setBeneficio(beneficio);
        canje.setPuntosGastados(beneficio.getCosto());
        return toResponse(canjeRepository.save(canje));
    }

    public List<CanjeResponse> misCanjes(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return canjeRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId())
                .stream().map(this::toResponse).toList();
    }

    private CanjeResponse toResponse(Canje c) {
        return new CanjeResponse(c.getId(), c.getBeneficio().getNombre(), c.getPuntosGastados(), c.getFecha());
    }
}