package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Hospedaje;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HospedajeRepository extends JpaRepository<Hospedaje, Integer> {

    @Query("SELECT h FROM Hospedaje h JOIN FETCH h.ciudad ORDER BY h.nombre ASC")
    List<Hospedaje> findAllConCiudad();

    List<Hospedaje> findByActivoTrueOrderByNombreAsc();

    Optional<Hospedaje> findByCiudadIdCiudadAndNombreIgnoreCase(Integer idCiudad, String nombre);
}
