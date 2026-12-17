package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Transporte;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransporteRepository extends JpaRepository<Transporte, Integer> {
    List<Transporte> findAllByOrderByNombreAsc();
    List<Transporte> findByActivoTrueOrderByNombreAsc();
    Optional<Transporte> findByNombreIgnoreCase(String nombre);
}
