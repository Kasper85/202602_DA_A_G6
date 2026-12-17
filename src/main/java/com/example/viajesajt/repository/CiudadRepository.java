package com.example.viajesajt.repository;

import com.example.viajesajt.entity.Ciudad;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CiudadRepository extends JpaRepository<Ciudad, Integer> {

    List<Ciudad> findAllByOrderByNombreAsc();

    Optional<Ciudad> findByNombreIgnoreCaseAndPaisIgnoreCase(String nombre, String pais);

    @Query("SELECT c FROM Ciudad c WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
         + "OR LOWER(c.pais) LIKE LOWER(CONCAT('%', :texto, '%')) ORDER BY c.nombre ASC")
    List<Ciudad> buscarPorTexto(@Param("texto") String texto);
}
