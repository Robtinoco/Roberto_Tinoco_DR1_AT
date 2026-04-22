package com.guilda.registro.domain.aventura.service;

import com.guilda.registro.domain.aventura.entity.Missao;
import com.guilda.registro.domain.aventura.entity.NivelPerigo;
import com.guilda.registro.domain.aventura.entity.StatusMissao;
import com.guilda.registro.domain.aventura.repository.MissaoRepository;
import com.guilda.registro.domain.aventura.repository.ParticipacaoMissaoRepository;
import com.guilda.registro.domain.aventura.repository.RankingParticipacaoProjection;
import com.guilda.registro.domain.aventura.repository.RelatorioMissaoProjection;
import com.guilda.registro.web.dto.RankingParticipacaoDTO;
import com.guilda.registro.web.dto.RelatorioMissaoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MissaoService {

    private final MissaoRepository missaoRepository;
    private final ParticipacaoMissaoRepository participacaoMissaoRepository;

    public MissaoService(MissaoRepository missaoRepository,
                         ParticipacaoMissaoRepository participacaoMissaoRepository) {
        this.missaoRepository = missaoRepository;
        this.participacaoMissaoRepository = participacaoMissaoRepository;
    }

    public Page<Missao> listar(StatusMissao status, NivelPerigo nivelPerigo,
                               LocalDateTime dataInicio, LocalDateTime dataFim,
                               Pageable pageable) {
        return missaoRepository.findByFiltros(status, nivelPerigo, dataInicio, dataFim, pageable);
    }

    public Missao consultarPorId(Long id) {
        return missaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Missão não encontrada"));
    }

    public List<RankingParticipacaoDTO> rankingParticipacao(LocalDateTime dataInicio, LocalDateTime dataFim) {
        List<RankingParticipacaoProjection> projections =
                participacaoMissaoRepository.rankingParticipacao(dataInicio, dataFim);
        return projections.stream()
                .map(p -> new RankingParticipacaoDTO(
                        p.getAventureiroId(),
                        p.getNome(),
                        p.getTotalParticipacoes(),
                        p.getSomaRecompensas(),
                        p.getTotalDestaques()))
                .collect(Collectors.toList());
    }

    public List<RelatorioMissaoDTO> relatorioMissoesComMetricas(LocalDateTime dataInicio, LocalDateTime dataFim) {
        List<RelatorioMissaoProjection> projections =
                participacaoMissaoRepository.relatorioMissoesComMetricas(dataInicio, dataFim);
        return projections.stream()
                .map(p -> new RelatorioMissaoDTO(
                        p.getMissaoId(),
                        p.getTitulo(),
                        p.getStatus(),
                        p.getNivelPerigo(),
                        p.getQuantidadeParticipantes(),
                        p.getTotalRecompensas()))
                .collect(Collectors.toList());
    }
}
