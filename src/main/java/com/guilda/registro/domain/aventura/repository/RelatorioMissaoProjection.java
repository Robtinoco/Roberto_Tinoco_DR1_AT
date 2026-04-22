package com.guilda.registro.domain.aventura.repository;

import java.math.BigDecimal;

public interface RelatorioMissaoProjection {
    Long getMissaoId();
    String getTitulo();
    String getStatus();
    String getNivelPerigo();
    Long getQuantidadeParticipantes();
    BigDecimal getTotalRecompensas();
}
