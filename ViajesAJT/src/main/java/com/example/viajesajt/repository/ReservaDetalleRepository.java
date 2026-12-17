package com.example.viajesajt.repository;

import com.example.viajesajt.entity.ReservaDetalle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaDetalleRepository extends JpaRepository<ReservaDetalle, Integer> {
    List<ReservaDetalle> findByReservaIdReserva(Integer idReserva);
}
