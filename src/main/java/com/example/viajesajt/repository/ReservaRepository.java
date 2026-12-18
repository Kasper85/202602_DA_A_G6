package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Reserva;
import com.example.viajesajt.entity.enums.EstadoReserva;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    Optional<Reserva> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("SELECT r FROM Reserva r WHERE r.usuario.idUsuario = :idUsuario ORDER BY r.fechaReserva DESC")
    List<Reserva> findByUsuario(@Param("idUsuario") Integer idUsuario);

    @Query("SELECT r FROM Reserva r JOIN FETCH r.usuario u JOIN FETCH u.persona "
         + "WHERE (:estado IS NULL OR r.estado = :estado) ORDER BY r.fechaReserva DESC")
    List<Reserva> findAllAdmin(@Param("estado") EstadoReserva estado);

    @Query("SELECT r FROM Reserva r WHERE r.estado = com.example.viajesajt.entity.enums.EstadoReserva.PENDIENTE "
         + "AND r.fechaExpiracion < :ahora "
         + "AND NOT EXISTS (SELECT p FROM Pago p WHERE p.reserva = r AND p.estado = com.example.viajesajt.entity.enums.EstadoPago.VALIDADO)")
    List<Reserva> findPendientesVencidasSinPagoValidado(@Param("ahora") LocalDateTime ahora);

    @Query("SELECT r FROM Reserva r WHERE r.estado = com.example.viajesajt.entity.enums.EstadoReserva.PENDIENTE "
         + "AND r.fechaExpiracion BETWEEN :desde AND :hasta "
         + "AND NOT EXISTS (SELECT p FROM Pago p WHERE p.reserva = r AND p.estado = com.example.viajesajt.entity.enums.EstadoPago.VALIDADO) "
         + "ORDER BY r.fechaExpiracion ASC")
    List<Reserva> findPendientesParaRecordatorio(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
