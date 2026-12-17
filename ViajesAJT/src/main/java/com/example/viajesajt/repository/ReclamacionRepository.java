package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Reclamacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReclamacionRepository extends JpaRepository<Reclamacion, Integer> {
    boolean existsByCodigo(String codigo);
}
