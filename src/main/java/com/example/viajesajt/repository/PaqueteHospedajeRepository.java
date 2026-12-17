package com.example.viajesajt.repository;

import com.example.viajesajt.entity.PaqueteHospedaje;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaqueteHospedajeRepository extends JpaRepository<PaqueteHospedaje, Integer> {

    @Query("SELECT ph FROM PaqueteHospedaje ph JOIN FETCH ph.hospedaje h JOIN FETCH h.ciudad "
         + "WHERE ph.paquete.idPaquete = :idPaquete ORDER BY ph.fechaCheckin ASC")
    List<PaqueteHospedaje> findByPaqueteOrdenado(@Param("idPaquete") Integer idPaquete);
}
