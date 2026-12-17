package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Pago;
import com.example.viajesajt.entity.enums.EstadoPago;
import com.example.viajesajt.entity.enums.MetodoPago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PagoRepository extends JpaRepository<Pago, Integer> {

    boolean existsByMetodoAndNumeroOperacion(MetodoPago metodo, String numeroOperacion);

    List<Pago> findByReservaIdReservaOrderByFechaPagoDesc(Integer idReserva);

    @Query("SELECT p FROM Pago p JOIN FETCH p.reserva r JOIN FETCH r.usuario u JOIN FETCH u.persona "
         + "ORDER BY CASE WHEN p.estado = com.example.viajesajt.entity.enums.EstadoPago.PENDIENTE THEN 0 ELSE 1 END, p.fechaPago DESC")
    List<Pago> findAllOrdenadosPendientesPrimero();

    long countByEstado(EstadoPago estado);
}
