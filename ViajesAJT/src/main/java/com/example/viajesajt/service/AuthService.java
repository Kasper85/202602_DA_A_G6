package com.example.viajesajt.service;

import com.example.viajesajt.entity.Persona;
import com.example.viajesajt.entity.Rol;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.entity.enums.TipoDocumento;
import com.example.viajesajt.repository.PersonaRepository;
import com.example.viajesajt.repository.RolRepository;
import com.example.viajesajt.repository.UsuarioRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Usuario autenticar(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Ingresa tu correo y contraseña.");
        }
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("Correo o contraseña incorrectos."));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalStateException("Tu cuenta está desactivada. Contacta al administrador.");
        }
        if (!passwordEncoder.matches(password, usuario.getPasswordHash())) {
            throw new IllegalArgumentException("Correo o contraseña incorrectos.");
        }
        return usuario;
    }

    @Transactional
    public Usuario registrarCliente(String nombres, String apellidos, TipoDocumento tipoDocumento,
                                    String numeroDocumento, LocalDate fechaNacimiento,
                                    String telefono, String email, String password) {
        String emailLimpio = email != null ? email.trim().toLowerCase() : "";
        String docLimpio = numeroDocumento != null ? numeroDocumento.trim() : "";

        if (usuarioRepository.existsByEmailIgnoreCase(emailLimpio)) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado.");
        }
        if (personaRepository.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, docLimpio).isPresent()) {
            throw new IllegalArgumentException("Ya existe una persona registrada con ese documento.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException("Rol CLIENTE no configurado en la base de datos."));

        Persona persona = new Persona();
        persona.setNombres(nombres.trim());
        persona.setApellidos(apellidos.trim());
        persona.setTipoDocumento(tipoDocumento);
        persona.setNumeroDocumento(docLimpio);
        persona.setFechaNacimiento(fechaNacimiento);
        persona.setTelefono(telefono != null && !telefono.isBlank() ? telefono.trim() : null);
        persona = personaRepository.save(persona);

        Usuario usuario = new Usuario();
        usuario.setPersona(persona);
        usuario.setRol(rolCliente);
        usuario.setEmail(emailLimpio);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setActivo(Boolean.TRUE);
        return usuarioRepository.save(usuario);
    }
}
