package com.example.viajesajt.repository;

import com.example.viajesajt.entity.ReservaPasajero;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaPasajeroRepository extends JpaRepository<ReservaPasajero, Integer> {
    List<ReservaPasajero> findByReservaDetalleIdReservaDetalle(Integer idReservaDetalle);
}
