package com.guilda.registro.web.controller;

import com.guilda.registro.domain.aventura.entity.Aventureiro;
import com.guilda.registro.domain.aventura.entity.ParticipacaoMissao;
import com.guilda.registro.web.dto.*;
import com.guilda.registro.domain.aventura.service.AventureiroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/aventureiros")
public class AventureiroController {

    private final AventureiroService aventureiroService;

    public AventureiroController(AventureiroService aventureiroService) {
        this.aventureiroService = aventureiroService;
    }

    @PostMapping
    public ResponseEntity<Aventureiro> registrar(@Valid @RequestBody AventureiroCreateDTO dto) {
        Aventureiro criado = aventureiroService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<Aventureiro>> listarAventureiros(
            @RequestParam(required = false) com.guilda.registro.domain.aventura.entity.ClasseAventureiro classe,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) Integer nivelMinimo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Aventureiro> pageResult = aventureiroService.listar(ativo, classe, nivelMinimo, pageRequest);

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Total-Count", String.valueOf(pageResult.getTotalElements()));
        headers.add("X-Page", String.valueOf(pageResult.getNumber()));
        headers.add("X-Size", String.valueOf(pageResult.getSize()));
        headers.add("X-Total-Pages", String.valueOf(pageResult.getTotalPages()));

        return ResponseEntity.ok().headers(headers).body(pageResult.getContent());
    }

    @GetMapping("/busca")
    public ResponseEntity<List<Aventureiro>> buscarPorNome(
            @RequestParam String nome,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nome") String ordenarPor) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(ordenarPor).ascending());
        Page<Aventureiro> pageResult = aventureiroService.buscarPorNome(nome, pageRequest);

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Total-Count", String.valueOf(pageResult.getTotalElements()));
        headers.add("X-Page", String.valueOf(pageResult.getNumber()));
        headers.add("X-Size", String.valueOf(pageResult.getSize()));
        headers.add("X-Total-Pages", String.valueOf(pageResult.getTotalPages()));

        return ResponseEntity.ok().headers(headers).body(pageResult.getContent());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AventureiroDetalheDTO> consultarPorId(@PathVariable Long id) {
        Aventureiro aventureiro = aventureiroService.consultarPorId(id);
        Long totalParticipacoes = aventureiroService.contarParticipacoes(id);
        ParticipacaoMissao ultimaMissao = aventureiroService.ultimaMissao(id);

        CompanheiroDTO companheiroDTO = null;
        if (aventureiro.getCompanheiro() != null) {
            companheiroDTO = new CompanheiroDTO();
            companheiroDTO.setNome(aventureiro.getCompanheiro().getNome());
            companheiroDTO.setEspecie(aventureiro.getCompanheiro().getEspecie());
            companheiroDTO.setLealdade(aventureiro.getCompanheiro().getIndiceLealdade());
        }

        AventureiroDetalheDTO.UltimaMissaoDTO ultimaMissaoDTO = null;
        if (ultimaMissao != null) {
            ultimaMissaoDTO = AventureiroDetalheDTO.UltimaMissaoDTO.builder()
                    .missaoId(ultimaMissao.getMissao().getId())
                    .titulo(ultimaMissao.getMissao().getTitulo())
                    .papel(ultimaMissao.getPapel().name())
                    .dataRegistro(ultimaMissao.getDataRegistro())
                    .build();
        }

        AventureiroDetalheDTO responseDTO = AventureiroDetalheDTO.builder()
                .id(aventureiro.getId())
                .nome(aventureiro.getNome())
                .classe(aventureiro.getClasse())
                .nivel(aventureiro.getNivel())
                .ativo(aventureiro.getAtivo())
                .dataCriacao(aventureiro.getDataCriacao())
                .dataAtualizacao(aventureiro.getDataAtualizacao())
                .companheiro(companheiroDTO)
                .totalParticipacoes(totalParticipacoes)
                .ultimaMissao(ultimaMissaoDTO)
                .build();

        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aventureiro> atualizar(@PathVariable Long id,
                                                  @Valid @RequestBody AventureiroUpdateDTO dto) {
        Aventureiro atualizado = aventureiroService.atualizar(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @PatchMapping("/{id}/encerrar")
    public ResponseEntity<Aventureiro> encerrarVinculo(@PathVariable Long id) {
        return ResponseEntity.ok(aventureiroService.encerrarVinculo(id));
    }

    @PatchMapping("/{id}/recrutar")
    public ResponseEntity<Aventureiro> recrutarNovamente(@PathVariable Long id) {
        return ResponseEntity.ok(aventureiroService.recrutarNovamente(id));
    }

    @PutMapping("/{id}/companheiro")
    public ResponseEntity<Aventureiro> definirCompanheiro(@PathVariable Long id,
                                                           @Valid @RequestBody CompanheiroDTO dto) {
        return ResponseEntity.ok(aventureiroService.definirCompanheiro(id, dto));
    }

    @DeleteMapping("/{id}/companheiro")
    public ResponseEntity<Void> removerCompanheiro(@PathVariable Long id) {
        aventureiroService.removerCompanheiro(id);
        return ResponseEntity.noContent().build();
    }
}
