package com.example.viajesajt.service;

import com.example.viajesajt.entity.Rol;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.repository.RolRepository;
import com.example.viajesajt.repository.UsuarioRepository;
import java.security.SecureRandom;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final String ALFABETO_TEMPORAL = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAllConDetalles();
    }

    /**
     * Listado administrativo con filtros en memoria (búsqueda por correo/nombre/documento, rol y estado).
     */
    public List<Usuario> buscarAdmin(String texto, String rol, Boolean activo) {
        String t = texto != null ? texto.trim().toLowerCase() : "";
        return usuarioRepository.findAllConDetalles().stream()
                .filter(u -> t.isEmpty()
                        || contiene(u.getEmail(), t)
                        || (u.getPersona() != null && contiene(u.getPersona().getNombreCompleto(), t))
                        || (u.getPersona() != null && contiene(u.getPersona().getNumeroDocumento(), t)))
                .filter(u -> rol == null || rol.isBlank()
                        || (u.getRol() != null && rol.equalsIgnoreCase(u.getRol().getNombre())))
                .filter(u -> activo == null || activo.equals(Boolean.TRUE.equals(u.getActivo())))
                .sorted(Comparator.comparing(Usuario::getIdUsuario))
                .toList();
    }

    public List<Rol> listarRoles() {
        return rolRepository.findAll().stream()
                .sorted(Comparator.comparing(Rol::getNombre))
                .toList();
    }

    public Usuario buscarPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        if (usuario.getPersona() != null) {
            usuario.getPersona().getNombreCompleto();
        }
        return usuario;
    }

    @Transactional
    public void toggleActivo(Integer idUsuario, Integer idAdminActual) {
        if (idUsuario.equals(idAdminActual)) {
            throw new IllegalStateException("No puedes desactivar tu propia cuenta de administrador.");
        }
        Usuario usuario = buscarPorId(idUsuario);
        usuario.setActivo(!Boolean.TRUE.equals(usuario.getActivo()));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void cambiarRol(Integer idUsuario, String nombreRol, Integer idAdminActual) {
        if (idUsuario.equals(idAdminActual) && !"ADMINISTRADOR".equals(nombreRol)) {
            throw new IllegalStateException("No puedes quitarte el rol ADMINISTRADOR a ti mismo.");
        }
        Usuario usuario = buscarPorId(idUsuario);
        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalArgumentException("Rol inválido: " + nombreRol));
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
    }

    /**
     * Restablece la contraseña del usuario a una temporal aleatoria (10 caracteres) y la guarda con BCrypt.
     *
     * @return la contraseña temporal en texto plano para notificarla por correo.
     */
    @Transactional
    public String resetPassword(Integer idUsuario) {
        Usuario usuario = buscarPorId(idUsuario);
        String temporal = generarPasswordTemporal(10);
        usuario.setPasswordHash(passwordEncoder.encode(temporal));
        usuarioRepository.save(usuario);
        return temporal;
    }

    private String generarPasswordTemporal(int longitud) {
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(ALFABETO_TEMPORAL.charAt(secureRandom.nextInt(ALFABETO_TEMPORAL.length())));
        }
        return sb.toString();
    }

    private boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }
}
