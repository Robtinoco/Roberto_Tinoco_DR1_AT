package com.guilda.registro.web.controller;

import com.guilda.registro.domain.aventura.entity.Missao;
import com.guilda.registro.web.dto.RankingParticipacaoDTO;
import com.guilda.registro.web.dto.RelatorioMissaoDTO;
import com.guilda.registro.domain.aventura.service.MissaoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/missoes")
public class MissaoController {

    private final MissaoService missaoService;

    public MissaoController(MissaoService missaoService) {
        this.missaoService = missaoService;
    }

    @GetMapping
    public ResponseEntity<List<Missao>> listarMissoes(
            @RequestParam(required = false) com.guilda.registro.domain.aventura.entity.StatusMissao status,
            @RequestParam(required = false) com.guilda.registro.domain.aventura.entity.NivelPerigo nivelPerigo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Missao> pageResult = missaoService.listar(status, nivelPerigo, dataInicio, dataFim, pageRequest);

        return ResponseEntity.ok(pageResult.getContent());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Missao> consultarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(missaoService.consultarPorId(id));
    }

    @GetMapping("/ranking")
    public ResponseEntity<List<RankingParticipacaoDTO>> rankingParticipacao(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim) {
        return ResponseEntity.ok(missaoService.rankingParticipacao(dataInicio, dataFim));
    }

    @GetMapping("/relatorio")
    public ResponseEntity<List<RelatorioMissaoDTO>> relatorioMissoes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim) {
        return ResponseEntity.ok(missaoService.relatorioMissoesComMetricas(dataInicio, dataFim));
    }
}
