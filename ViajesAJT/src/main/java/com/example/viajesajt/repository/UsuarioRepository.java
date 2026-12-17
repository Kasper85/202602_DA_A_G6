package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("SELECT u FROM Usuario u JOIN FETCH u.persona JOIN FETCH u.rol ORDER BY u.idUsuario ASC")
    List<Usuario> findAllConDetalles();
}
