package com.ryanmansano.estadoscidades.repository;

import com.ryanmansano.estadoscidades.model.Estado;
import com.ryanmansano.estadoscidades.model.Regiao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstadoRepository extends JpaRepository<Estado, Long> {

    Optional<Estado> findBySigla(String sigla);

    boolean existsBySigla(String sigla);

    List<Estado> findAllByOrderByNomeAsc();

    List<Estado> findByRegiaoOrderByNomeAsc(Regiao regiao);
}
