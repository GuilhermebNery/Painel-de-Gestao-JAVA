package com.oxynhub.repository;

import com.oxynhub.model.Chamado;
import com.oxynhub.model.PrioridadeChamado;
import com.oxynhub.model.StatusChamado;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    @EntityGraph(attributePaths = {"categoria", "responsavel"})
    @Query("""
            SELECT c FROM Chamado c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:prioridade IS NULL OR c.prioridade = :prioridade)
            ORDER BY c.dataCriacao DESC
            """)
    List<Chamado> buscarComFiltros(
            @Param("status") StatusChamado status,
            @Param("prioridade") PrioridadeChamado prioridade
    );

    @EntityGraph(attributePaths = {"categoria", "responsavel", "historicos"})
    Optional<Chamado> findDetalhadoById(Long id);

    List<Chamado> findByStatusAndAtrasadoFalseAndDataAtualizacaoBefore(
            StatusChamado status,
            LocalDateTime limite
    );

    @Query("SELECT c.status, COUNT(c) FROM Chamado c GROUP BY c.status")
    List<Object[]> contarChamadosPorStatus();

    @Query("SELECT c.categoria.nome, COUNT(c) FROM Chamado c GROUP BY c.categoria.nome ORDER BY COUNT(c) DESC")
    List<Object[]> contarChamadosPorCategoria();

    long countByAtrasadoTrue();
}
