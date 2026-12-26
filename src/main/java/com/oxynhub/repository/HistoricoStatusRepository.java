package com.oxynhub.repository;

import com.oxynhub.model.HistoricoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Long> {

    List<HistoricoStatus> findByChamadoIdOrderByDataAlteracaoDesc(Long chamadoId);
}
