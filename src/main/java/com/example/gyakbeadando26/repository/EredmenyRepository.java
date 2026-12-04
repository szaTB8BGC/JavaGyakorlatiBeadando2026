
package com.example.gyakbeadando26.repository;

import com.example.gyakbeadando26.entity.Eredmeny;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EredmenyRepository
        extends JpaRepository<Eredmeny, Integer> {

    List<Eredmeny> findAllByOrderByGp_DatumDesc();

    List<Eredmeny> findByPilota_Az(Integer az);

    List<Eredmeny> findByHelyezes(Integer helyezes);

    List<Eredmeny> findByCsapat(String csapat);

    boolean existsByPilota_Az(Integer az);

    @Query("""
            SELECT e.pilota.nev, COUNT(e)
            FROM Eredmeny e
            WHERE e.helyezes = 1
            GROUP BY e.pilota.az, e.pilota.nev
            ORDER BY COUNT(e) DESC
            """)
    List<Object[]> findGyozelmekPilotonkent();

}
