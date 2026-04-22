package com.guilda.registro.domain.aventura.repository;

import com.guilda.registro.domain.aventura.entity.ParticipacaoMissao;
import com.guilda.registro.domain.aventura.entity.ParticipacaoMissaoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ParticipacaoMissaoRepository extends JpaRepository<ParticipacaoMissao, ParticipacaoMissaoId> {

    @Query("SELECT a.id AS aventureiroId, a.nome AS nome, COUNT(p) AS totalParticipacoes, " +
           "COALESCE(SUM(p.recompensaOuro), 0) AS somaRecompensas, " +
           "SUM(CASE WHEN p.destaque = true THEN 1L ELSE 0L END) AS totalDestaques " +
           "FROM ParticipacaoMissao p JOIN p.aventureiro a " +
           "WHERE (:dataInicio IS NULL OR p.dataRegistro >= :dataInicio) " +
           "AND (:dataFim IS NULL OR p.dataRegistro <= :dataFim) " +
           "GROUP BY a.id, a.nome " +
           "ORDER BY COUNT(p) DESC")
    List<RankingParticipacaoProjection> rankingParticipacao(
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT m.id AS missaoId, m.titulo AS titulo, m.status AS status, m.nivelPerigo AS nivelPerigo, " +
           "COUNT(p) AS quantidadeParticipantes, COALESCE(SUM(p.recompensaOuro), 0) AS totalRecompensas " +
           "FROM Missao m LEFT JOIN m.participacoes p " +
           "WHERE (:dataInicio IS NULL OR m.dataCriacao >= :dataInicio) " +
           "AND (:dataFim IS NULL OR m.dataCriacao <= :dataFim) " +
           "GROUP BY m.id, m.titulo, m.status, m.nivelPerigo " +
           "ORDER BY m.id ASC")
    List<RelatorioMissaoProjection> relatorioMissoesComMetricas(
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT COUNT(p) FROM ParticipacaoMissao p WHERE p.aventureiro.id = :aventureiroId")
    Long countByAventureiroId(@Param("aventureiroId") Long aventureiroId);

    @Query("SELECT p FROM ParticipacaoMissao p WHERE p.aventureiro.id = :aventureiroId ORDER BY p.dataRegistro DESC")
    List<ParticipacaoMissao> findByAventureiroIdOrderByDataRegistroDesc(@Param("aventureiroId") Long aventureiroId);
}
