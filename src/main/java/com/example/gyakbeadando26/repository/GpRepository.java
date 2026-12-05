
package com.example.gyakbeadando26.repository;

import com.example.gyakbeadando26.entity.Gp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GpRepository extends JpaRepository<Gp, LocalDate> {

    List<Gp> findAllByOrderByDatumDesc();

    // Nagydíjak száma évenként
    @Query("""
            SELECT YEAR(g.datum), COUNT(g)
            FROM Gp g
            GROUP BY YEAR(g.datum)
            ORDER BY YEAR(g.datum) ASC
            """)
    List<Object[]> findNagydijakEvenkent();

}
