package com.example.Backend_ev3.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Backend_ev3.dto.PerfilRequest;
import com.example.Backend_ev3.dto.RegistroRequest;
import com.example.Backend_ev3.dto.UsuarioRequest;
import com.example.Backend_ev3.dto.UsuarioResponse;
import com.example.Backend_ev3.entity.Rol;
import com.example.Backend_ev3.entity.Usuario;
import com.example.Backend_ev3.exception.RecursoNoEncontradoException;
import com.example.Backend_ev3.exception.ReglaNegocioException;
import com.example.Backend_ev3.repository.UsuarioRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    // Registro público (/registro del frontend): SIEMPRE crea un CLIENTE.
    // Así nadie puede registrarse como administrador mandando "rol" en el JSON.
    @Transactional
    public UsuarioResponse registrarCliente(RegistroRequest request) {
        return guardar(request.nombre(), request.correo(), request.contrasena(), null, Rol.CLIENTE);
    }

    // Creación por el administrador, con el rol que elija
    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        return guardar(request.nombre(), request.correo(), request.contrasena(), request.telefono(), request.rol());
    }

    // "Eliminar" = desactivar. No se borra para no romper las boletas históricas.
    @Transactional
    public void desactivar(Long id) {
        buscar(id).setActivo(false);
    }

    // Edición del propio perfil el usuario se identifica por su token (correo)
    @Transactional
    public UsuarioResponse actualizarPerfil(String correo, PerfilRequest request) {
        Usuario u = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        u.setNombre(request.nombre().trim());
        u.setTelefono(request.telefono() == null ? null : request.telefono().trim());
        return toResponse(u);
    }

    private UsuarioResponse guardar(String nombre, String correo, String contrasena, String telefono, Rol rol) {
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setContrasena(passwordEncoder.encode(contrasena)); // se guarda el HASH, nunca el texto plano
        u.setTelefono(telefono);
        u.setRol(rol);
        u.setActivo(true);
        return toResponse(usuarioRepository.save(u));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    private UsuarioResponse toResponse(Usuario u) {
        return UsuarioResponse.de(u);
    }
}