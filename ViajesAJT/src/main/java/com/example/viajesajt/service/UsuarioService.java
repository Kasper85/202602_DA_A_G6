package com.example.viajesajt.service;

import com.example.viajesajt.entity.Rol;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.repository.RolRepository;
import com.example.viajesajt.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAllConDetalles();
    }

    public Usuario buscarPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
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
}
