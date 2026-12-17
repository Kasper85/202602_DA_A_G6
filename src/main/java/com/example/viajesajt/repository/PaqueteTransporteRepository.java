package com.example.viajesajt.repository;

import com.example.viajesajt.entity.PaqueteTransporte;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaqueteTransporteRepository extends JpaRepository<PaqueteTransporte, Integer> {

    @Query("SELECT pt FROM PaqueteTransporte pt JOIN FETCH pt.transporte "
         + "JOIN FETCH pt.ciudadOrigen JOIN FETCH pt.ciudadDestino "
         + "WHERE pt.paquete.idPaquete = :idPaquete ORDER BY pt.orden ASC")
    List<PaqueteTransporte> findByPaqueteOrdenado(@Param("idPaquete") Integer idPaquete);

    boolean existsByPaqueteIdPaqueteAndOrden(Integer idPaquete, Byte orden);
}
