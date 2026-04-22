package com.guilda.registro.domain.operacoes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Entity
@Immutable
@Table(name = "vw_painel_tatico_missao", schema = "operacoes")
public class PainelTaticoMissao {

    @Id
    @Column(name = "missao_id")
    private Long missaoId;

    @Column(name = "titulo")
    private String titulo;

    @Column(name = "status")
    private String status;

    @Column(name = "nivel_perigo")
    private String nivelPerigo;

    @Column(name = "organizacao_id")
    private Long organizacaoId;

    @Column(name = "total_participantes")
    private Integer totalParticipantes;

    @Column(name = "nivel_medio_equipe")
    private BigDecimal nivelMedioEquipe;

    @Column(name = "total_recompensa")
    private BigDecimal totalRecompensa;

    @Column(name = "total_mvps")
    private Integer totalMvps;

    @Column(name = "participantes_com_companheiro")
    private Integer participantesComCompanheiro;

    @Column(name = "ultima_atualizacao")
    private ZonedDateTime ultimaAtualizacao;

    @Column(name = "indice_prontidao")
    private BigDecimal indiceProntidao;

    public Long getMissaoId() { return missaoId; }
    public String getTitulo() { return titulo; }
    public String getStatus() { return status; }
    public String getNivelPerigo() { return nivelPerigo; }
    public Long getOrganizacaoId() { return organizacaoId; }
    public Integer getTotalParticipantes() { return totalParticipantes; }
    public BigDecimal getNivelMedioEquipe() { return nivelMedioEquipe; }
    public BigDecimal getTotalRecompensa() { return totalRecompensa; }
    public Integer getTotalMvps() { return totalMvps; }
    public Integer getParticipantesComCompanheiro() { return participantesComCompanheiro; }
    public ZonedDateTime getUltimaAtualizacao() { return ultimaAtualizacao; }
    public BigDecimal getIndiceProntidao() { return indiceProntidao; }
}
