package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Rol;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Byte> {
    Optional<Rol> findByNombre(String nombre);
}
