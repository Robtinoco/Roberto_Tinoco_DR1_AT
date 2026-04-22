package com.guilda.registro.domain.aventura.repository;

import java.math.BigDecimal;

public interface RankingParticipacaoProjection {
    Long getAventureiroId();
    String getNome();
    Long getTotalParticipacoes();
    BigDecimal getSomaRecompensas();
    Long getTotalDestaques();
}
