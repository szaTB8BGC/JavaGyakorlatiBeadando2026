
package com.example.gyakbeadando26.repository;

import com.example.gyakbeadando26.entity.Pilota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PilotaRepository extends JpaRepository<Pilota, Integer> {

    List<Pilota> findAllByOrderByNevAsc();

    List<Pilota> findByNemzet(String nemzet);

    List<Pilota> findByNevContainingIgnoreCase(String nev);

    // Pilóták száma nemzetiség szerint
    @Query("""
            SELECT p.nemzet, COUNT(p)
            FROM Pilota p
            GROUP BY p.nemzet
            ORDER BY COUNT(p) DESC, p.nemzet ASC
            """)
    List<Object[]> findPilotakNemzetisegSzerint();

}
