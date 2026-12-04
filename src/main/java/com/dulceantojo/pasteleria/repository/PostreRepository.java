package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.Postre;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostreRepository extends JpaRepository<Postre, Integer> {

    List<Postre> findByActivoTrueOrderByNombreAsc();

    // Consulta 1 (derivada): postres activos de una categoría, ordenados por nombre
    List<Postre> findByCategoria_IdCategoriaAndActivoTrueOrderByNombreAsc(Integer idCategoria);

    // Consulta 2 (JPQL): con existencias y precio dentro de un rango
    @Query("SELECT p FROM Postre p WHERE p.existencias > 0 AND p.precio BETWEEN :minimo AND :maximo ORDER BY p.precio ASC")
    List<Postre> buscarDisponiblesPorRangoPrecio(@Param("minimo") BigDecimal minimo,
                                                 @Param("maximo") BigDecimal maximo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Postre p WHERE p.idPostre = :idPostre")
    Optional<Postre> buscarParaActualizar(@Param("idPostre") Integer idPostre);
}
