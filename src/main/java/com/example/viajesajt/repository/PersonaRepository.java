package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Persona;
import com.example.viajesajt.entity.enums.TipoDocumento;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonaRepository extends JpaRepository<Persona, Integer> {
    Optional<Persona> findByTipoDocumentoAndNumeroDocumento(TipoDocumento tipoDocumento, String numeroDocumento);
}
