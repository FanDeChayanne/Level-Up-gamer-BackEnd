package com.example.Backend_ev3.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.Backend_ev3.entity.Beneficio;
import com.example.Backend_ev3.entity.Categoria;
import com.example.Backend_ev3.entity.Producto;
import com.example.Backend_ev3.entity.Rol;
import com.example.Backend_ev3.entity.Usuario;
import com.example.Backend_ev3.repository.CategoriaRepository;
import com.example.Backend_ev3.repository.ProductoRepository;
import com.example.Backend_ev3.repository.UsuarioRepository;
import com.example.Backend_ev3.repository.BeneficioRepository;

// CommandLineRunner: se ejecuta una vez, justo después de que arranca la aplicación
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;
    private final BeneficioRepository beneficioRepository;

    @Override
    public void run(String... args) {
        // Con MySQL esto evita duplicar datos cada vez que se reinicia el backend
        if (usuarioRepository.count() == 0) {
            crearUsuario("Administrador", "admin@levelup.cl", "admin123", Rol.ADMINISTRADOR);
            crearUsuario("Vendedor", "vendedor@levelup.cl", "vende123", Rol.VENDEDOR);
        }

        if (categoriaRepository.count() == 0) {
            Categoria consolas = categoriaRepository.save(nuevaCategoria("Consolas"));
            Categoria accesorios = categoriaRepository.save(nuevaCategoria("Accesorios"));
            Categoria computadores = categoriaRepository.save(nuevaCategoria("Computadores Gamers"));
            Categoria mouse = categoriaRepository.save(nuevaCategoria("Mouse"));

            productoRepository.save(nuevoProducto("Mando DualSense PS5", 676767, 15, "mando.jpg", consolas));
            productoRepository.save(nuevoProducto("Grand Theft Auto VI (PS5)", 69990, 20, "gta.webp", consolas));
            productoRepository.save(nuevoProducto("Audífonos HyperX Cloud II", 89990, 10, "auris.webp", accesorios));
            productoRepository.save(nuevoProducto("Teclado Redragon Kumara", 32990, 12, "teclado.webp", accesorios));
            productoRepository.save(nuevoProducto("Mouse Logitech G305", 29990, 25, "mouse.webp", mouse));
            productoRepository
                    .save(nuevoProducto("Monitor Gamer 24 FHD 165Hz", 119990, 8, "monitor.jpg", computadores));
        }

        if (beneficioRepository.count() == 0) {
            beneficioRepository.save(new Beneficio(null, "Cupón 10% de descuento", 500, true));
            beneficioRepository.save(new Beneficio(null, "Envío gratis — 3 usos", 1000, true));
            beneficioRepository.save(new Beneficio(null, "$10.000 CLP en crédito", 2500, true));
        }
    }

    private void crearUsuario(String nombre, String correo, String clave, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setContrasena(passwordEncoder.encode(clave));
        u.setRol(rol);
        u.setActivo(true);
        usuarioRepository.save(u);
    }

    private Categoria nuevaCategoria(String nombre) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        return c;
    }

    private Producto nuevoProducto(String nombre, int precio, int stock, String imagen, Categoria categoria) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(nombre);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setImagen(imagen);
        p.setCategoria(categoria);
        return p;
    }

}