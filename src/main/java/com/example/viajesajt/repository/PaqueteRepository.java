package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.enums.AmbitoPaquete;
import com.example.viajesajt.entity.enums.EstadoPaquete;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaqueteRepository extends JpaRepository<Paquete, Integer> {

    @Query("SELECT p FROM Paquete p JOIN FETCH p.ciudadDestino WHERE p.estado = :estado ORDER BY p.fechaSalida ASC")
    List<Paquete> findDestacados(@Param("estado") EstadoPaquete estado, Pageable pageable);

    @Query(value = "SELECT p FROM Paquete p JOIN FETCH p.ciudadDestino c "
            + "WHERE (:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "       OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))) "
            + "AND (:idCiudad IS NULL OR c.idCiudad = :idCiudad) "
            + "AND (:ambito IS NULL OR p.ambito = :ambito) "
            + "AND (:precioMin IS NULL OR p.precio >= :precioMin) "
            + "AND (:precioMax IS NULL OR p.precio <= :precioMax) "
            + "AND p.estado IN (com.example.viajesajt.entity.enums.EstadoPaquete.DISPONIBLE, com.example.viajesajt.entity.enums.EstadoPaquete.AGOTADO)",
           countQuery = "SELECT COUNT(p) FROM Paquete p JOIN p.ciudadDestino c "
            + "WHERE (:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "       OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))) "
            + "AND (:idCiudad IS NULL OR c.idCiudad = :idCiudad) "
            + "AND (:ambito IS NULL OR p.ambito = :ambito) "
            + "AND (:precioMin IS NULL OR p.precio >= :precioMin) "
            + "AND (:precioMax IS NULL OR p.precio <= :precioMax) "
            + "AND p.estado IN (com.example.viajesajt.entity.enums.EstadoPaquete.DISPONIBLE, com.example.viajesajt.entity.enums.EstadoPaquete.AGOTADO)")
    Page<Paquete> buscarCatalogo(@Param("texto") String texto,
                                 @Param("idCiudad") Integer idCiudad,
                                 @Param("ambito") AmbitoPaquete ambito,
                                 @Param("precioMin") BigDecimal precioMin,
                                 @Param("precioMax") BigDecimal precioMax,
                                 Pageable pageable);

    @Query("SELECT p FROM Paquete p JOIN FETCH p.ciudadDestino ORDER BY p.fechaSalida DESC")
    List<Paquete> findAllConCiudad();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Paquete p WHERE p.idPaquete = :id")
    Optional<Paquete> findByIdConBloqueo(@Param("id") Integer id);
}
