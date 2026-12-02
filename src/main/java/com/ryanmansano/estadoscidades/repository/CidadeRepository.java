package com.ryanmansano.estadoscidades.repository;

import com.ryanmansano.estadoscidades.model.Cidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CidadeRepository extends JpaRepository<Cidade, Long> {

    /**
     * Busca paginada com filtros opcionais: parte do nome (sem diferenciar maiúsculas) e sigla do estado.
     */
    @Query(value = """
            select c from Cidade c join fetch c.estado e
            where (:nome is null or lower(c.nome) like lower(concat('%', :nome, '%')))
              and (:uf is null or e.sigla = :uf)
            """,
            countQuery = """
            select count(c) from Cidade c join c.estado e
            where (:nome is null or lower(c.nome) like lower(concat('%', :nome, '%')))
              and (:uf is null or e.sigla = :uf)
            """)
    Page<Cidade> buscar(@Param("nome") String nome, @Param("uf") String uf, Pageable pageable);

    @Query("select c from Cidade c join fetch c.estado where c.id = :id")
    Optional<Cidade> buscarComEstado(@Param("id") Long id);

    @Query("select c from Cidade c join fetch c.estado e where e.id = :estadoId order by c.nome")
    List<Cidade> listarPorEstado(@Param("estadoId") Long estadoId);

    @Query("select c from Cidade c join fetch c.estado e where e.id = :estadoId and c.capital = true")
    Optional<Cidade> buscarCapital(@Param("estadoId") Long estadoId);

    boolean existsByEstadoIdAndNomeIgnoreCase(Long estadoId, String nome);

    boolean existsByEstadoIdAndNomeIgnoreCaseAndIdNot(Long estadoId, String nome, Long id);

    boolean existsByEstadoIdAndCapitalTrue(Long estadoId);

    boolean existsByEstadoIdAndCapitalTrueAndIdNot(Long estadoId, Long id);

    long countByEstadoId(Long estadoId);
}
